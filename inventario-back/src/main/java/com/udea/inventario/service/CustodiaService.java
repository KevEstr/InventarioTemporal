package com.udea.inventario.service;

import com.udea.inventario.domain.entity.Bien;
import com.udea.inventario.domain.entity.BienCustodia;
import com.udea.inventario.domain.entity.Responsable;
import com.udea.inventario.domain.enums.MotivoCustodia;
import com.udea.inventario.dto.HistorialBienDTO;
import com.udea.inventario.exception.ResourceNotFoundException;
import com.udea.inventario.repository.BienCustodiaRepository;
import com.udea.inventario.repository.BienRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio centralizado para registrar y consultar el historial de custodia de bienes.
 *
 * <p>Cada cambio de responsable debe pasar por {@link #registrar} para que quede
 * trazado en la tabla {@code bien_custodia}. Se usa propagación {@code MANDATORY}
 * para garantizar que siempre se invoque dentro de una transacción existente.</p>
 */
@Service
public class CustodiaService {

    private static final Logger log = LoggerFactory.getLogger(CustodiaService.class);

    private final BienCustodiaRepository custodiaRepository;
    private final BienRepository bienRepository;

    public CustodiaService(BienCustodiaRepository custodiaRepository,
                           BienRepository bienRepository) {
        this.custodiaRepository = custodiaRepository;
        this.bienRepository = bienRepository;
    }

    /**
     * Registra un cambio de custodia. Debe llamarse <strong>dentro de la misma
     * transacción</strong> en la que se modifica {@code bien.responsableActual}.
     *
     * @param bien                  bien cuya custodia cambia
     * @param responsableAnterior   responsable previo (puede ser null en carga inicial)
     * @param responsableNuevo      nuevo responsable
     * @param motivo                motivo del cambio
     * @param documentoId           id del documento asociado (traslado, reintegro…) o null
     * @param documentoReferencia   número legible del documento o null
     * @param observaciones         contexto adicional o null
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(Bien bien,
                          Responsable responsableAnterior,
                          Responsable responsableNuevo,
                          MotivoCustodia motivo,
                          Long documentoId,
                          String documentoReferencia,
                          String observaciones) {

        BienCustodia custodia = new BienCustodia();
        custodia.setBien(bien);
        custodia.setResponsableAnterior(responsableAnterior);
        custodia.setResponsableAnteriorNombre(
                responsableAnterior == null ? null : responsableAnterior.getNombre());
        custodia.setResponsableNuevo(responsableNuevo);
        custodia.setResponsableNuevoNombre(responsableNuevo.getNombre());
        custodia.setMotivo(motivo);
        custodia.setDocumentoId(documentoId);
        custodia.setDocumentoReferencia(documentoReferencia);
        custodia.setObservaciones(observaciones);

        custodiaRepository.save(custodia);

        log.debug("Custodia registrada: bien={} motivo={} anterior='{}' nuevo='{}'",
                bien.getCodigoActivo(), motivo,
                responsableAnterior == null ? "—" : responsableAnterior.getNombre(),
                responsableNuevo.getNombre());
    }

    /**
     * Devuelve el historial completo de un bien ordenado cronológicamente.
     * El bien se identifica por su id interno.
     *
     * @param bienId id del bien
     * @return HistorialBienDTO con datos actuales del bien y lista de eventos
     */
    @Transactional(readOnly = true)
    public HistorialBienDTO historial(Long bienId) {
        Bien bien = bienRepository.findById(bienId)
                .orElseThrow(() -> ResourceNotFoundException.of("Bien", bienId));

        List<BienCustodia> custodias = custodiaRepository.findByBienIdOrderByCreatedAtAsc(bienId);

        HistorialBienDTO.ResumenBienDTO resumen = new HistorialBienDTO.ResumenBienDTO(
                bien.getId(),
                bien.getCodigoActivo(),
                bien.getNumeroInventario(),
                bien.getDescripcion(),
                bien.getMarca(),
                bien.getSerial(),
                bien.getEstado(),
                bien.getResponsableActual() == null
                        ? null : bien.getResponsableActual().getNombre());

        List<HistorialBienDTO.EventoDTO> eventos = custodias.stream()
                .map(c -> new HistorialBienDTO.EventoDTO(
                        c.getMotivo(),
                        c.getCreatedAt(),
                        c.getResponsableAnteriorNombre(),
                        c.getResponsableNuevoNombre(),
                        c.getDocumentoReferencia(),
                        c.getObservaciones()))
                .toList();

        return new HistorialBienDTO(resumen, eventos);
    }
}
