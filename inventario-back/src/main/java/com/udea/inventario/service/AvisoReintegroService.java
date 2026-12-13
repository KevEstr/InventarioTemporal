package com.udea.inventario.service;

import com.udea.inventario.domain.entity.AvisoReintegro;
import com.udea.inventario.domain.entity.AvisoReintegroItem;
import com.udea.inventario.domain.entity.Bien;
import com.udea.inventario.domain.entity.Reintegro;
import com.udea.inventario.domain.entity.ReintegroItem;
import com.udea.inventario.domain.entity.Responsable;
import com.udea.inventario.domain.enums.EstadoBien;
import com.udea.inventario.domain.enums.EstadoReintegro;
import com.udea.inventario.dto.AvisoReintegroDTO;
import com.udea.inventario.dto.CrearAvisoReintegroRequest;
import com.udea.inventario.dto.ReintegroDTO;
import com.udea.inventario.exception.BusinessException;
import com.udea.inventario.exception.ResourceNotFoundException;
import com.udea.inventario.mapper.DomainMapper;
import com.udea.inventario.repository.AvisoReintegroRepository;
import com.udea.inventario.repository.BienRepository;
import com.udea.inventario.repository.ReintegroRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Gestiona los avisos de reintegro: el reportante informa al dueño de bienes que debería
 * generar un reintegro. Cuando el dueño acepta, se crea el reintegro automáticamente.
 */
@Service
public class AvisoReintegroService {

    private static final Logger log = LoggerFactory.getLogger(AvisoReintegroService.class);

    private final AvisoReintegroRepository avisoRepository;
    private final BienRepository bienRepository;
    private final ReintegroRepository reintegroRepository;
    private final ResponsableService responsableService;

    public AvisoReintegroService(AvisoReintegroRepository avisoRepository,
                                 BienRepository bienRepository,
                                 ReintegroRepository reintegroRepository,
                                 ResponsableService responsableService) {
        this.avisoRepository = avisoRepository;
        this.bienRepository = bienRepository;
        this.reintegroRepository = reintegroRepository;
        this.responsableService = responsableService;
    }

    /**
     * Crea un aviso de reintegro dirigido al dueño de los bienes.
     */
    @Transactional
    public AvisoReintegroDTO crear(Long reportanteId, CrearAvisoReintegroRequest request) {
        if (reportanteId.equals(request.responsableDestinoId())) {
            throw new BusinessException("No puede enviarse un aviso de reintegro a sí mismo");
        }

        Responsable destino = responsableService.obtenerPorId(request.responsableDestinoId());
        Responsable reportante = responsableService.obtenerPorId(reportanteId);

        AvisoReintegro aviso = new AvisoReintegro();
        aviso.setResponsableDestino(destino);
        aviso.setReportante(reportante);
        aviso.setReportanteNombre(reportante.getNombre());
        aviso.setObservaciones(request.observaciones() == null || request.observaciones().isBlank()
                ? null : request.observaciones().trim());
        aviso.setEstado(AvisoReintegro.Estado.PENDIENTE);

        List<Bien> bienesDestino = bienRepository.findByResponsableActualId(destino.getId());
        for (String numeroInventario : request.numerosInventario()) {
            Bien bien = bienesDestino.stream()
                    .filter(b -> numeroInventario.equals(b.getNumeroInventario()))
                    .findFirst()
                    .orElseThrow(() -> new BusinessException(
                            "El bien con número de inventario '%s' no figura a nombre de %s"
                                    .formatted(numeroInventario, destino.getNombre())));

            AvisoReintegroItem item = new AvisoReintegroItem();
            item.setBien(bien);
            item.setCodigoActivo(bien.getCodigoActivo());
            item.setNumeroInventario(bien.getNumeroInventario());
            item.setDescripcion(bien.getDescripcion());
            aviso.addItem(item);
        }

        AvisoReintegro guardado = avisoRepository.save(aviso);
        log.info("Aviso de reintegro creado (id={}): '{}' solicita a '{}' que reintegre {} bien(es)",
                guardado.getId(), reportante.getNombre(), destino.getNombre(), guardado.getItems().size());
        return toDto(guardado);
    }

    /** Avisos recibidos por la cuenta autenticada (como responsable destino). */
    @Transactional(readOnly = true)
    public List<AvisoReintegroDTO> recibidos(Long responsableId) {
        return avisoRepository.findByResponsableDestinoIdOrderByCreatedAtDesc(responsableId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public long contarPendientes(Long responsableId) {
        return avisoRepository.countByResponsableDestinoIdAndEstado(
                responsableId, AvisoReintegro.Estado.PENDIENTE);
    }

    /**
     * El dueño de los bienes acepta el aviso y se genera el reintegro automáticamente
     * con los bienes indicados.
     */
    @Transactional
    public ReintegroDTO generarReintegro(Long avisoId, Long solicitanteId) {
        AvisoReintegro aviso = obtenerEntidad(avisoId);
        if (!aviso.getResponsableDestino().getId().equals(solicitanteId)) {
            throw new BusinessException("Solo el responsable destino puede atender este aviso");
        }
        if (aviso.getEstado() != AvisoReintegro.Estado.PENDIENTE) {
            throw new BusinessException("Este aviso ya fue atendido o rechazado");
        }

        Responsable responsable = aviso.getResponsableDestino();

        // Crear el reintegro con los bienes del aviso
        Reintegro reintegro = new Reintegro();
        reintegro.setResponsable(responsable);
        reintegro.setFechaSolicitud(LocalDate.now());
        reintegro.setEstado(EstadoReintegro.PENDIENTE_TICKET);

        for (AvisoReintegroItem avisoItem : aviso.getItems()) {
            Bien bien = avisoItem.getBien();
            if (bien == null) {
                continue;
            }
            if (bien.getEstado() != EstadoBien.ACTIVO) {
                throw new BusinessException(
                        "El bien '%s' no está disponible para reintegro (estado %s)"
                                .formatted(avisoItem.getNumeroInventario(), bien.getEstado()));
            }

            bien.setEstado(EstadoBien.EN_REINTEGRO);
            bienRepository.save(bien);

            ReintegroItem reintegroItem = new ReintegroItem();
            reintegroItem.setBien(bien);
            reintegroItem.setCodigoActivo(bien.getCodigoActivo());
            reintegroItem.setNumeroInventario(bien.getNumeroInventario());
            reintegroItem.setDescripcion(bien.getDescripcion());
            reintegroItem.setMarca(bien.getMarca());
            reintegroItem.setSerial(bien.getSerial());
            reintegroItem.setUbicacion(bien.getUbicacion());
            reintegro.addItem(reintegroItem);
        }

        Reintegro guardado = reintegroRepository.save(reintegro);

        aviso.setReintegro(guardado);
        aviso.setEstado(AvisoReintegro.Estado.ATENDIDO);
        aviso.setAtendidoAt(Instant.now());

        log.info("Aviso {} atendido: reintegro {} generado con {} bienes",
                avisoId, guardado.getId(), guardado.getItems().size());
        return DomainMapper.toDto(guardado);
    }

    /** Rechaza un aviso de reintegro pendiente. */
    @Transactional
    public AvisoReintegroDTO rechazar(Long avisoId, Long solicitanteId) {
        AvisoReintegro aviso = obtenerEntidad(avisoId);
        if (!aviso.getResponsableDestino().getId().equals(solicitanteId)) {
            throw new BusinessException("Solo el responsable destino puede rechazar este aviso");
        }
        if (aviso.getEstado() != AvisoReintegro.Estado.PENDIENTE) {
            throw new BusinessException("Solo se puede rechazar un aviso pendiente");
        }
        aviso.setEstado(AvisoReintegro.Estado.RECHAZADO);
        return toDto(aviso);
    }

    private AvisoReintegro obtenerEntidad(Long id) {
        return avisoRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Aviso de reintegro", id));
    }

    private AvisoReintegroDTO toDto(AvisoReintegro aviso) {
        List<AvisoReintegroDTO.ItemDTO> items = aviso.getItems().stream()
                .map(i -> new AvisoReintegroDTO.ItemDTO(
                        i.getCodigoActivo(), i.getNumeroInventario(), i.getDescripcion()))
                .toList();
        return new AvisoReintegroDTO(
                aviso.getId(),
                aviso.getResponsableDestino().getNombre(),
                aviso.getResponsableDestino().getCedula(),
                aviso.getReportanteNombre(),
                aviso.getObservaciones(),
                aviso.getEstado(),
                aviso.getReintegro() != null ? aviso.getReintegro().getId() : null,
                aviso.getCreatedAt(),
                aviso.getAtendidoAt(),
                items
        );
    }
}
