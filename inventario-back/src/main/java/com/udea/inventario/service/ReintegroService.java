package com.udea.inventario.service;

import com.udea.inventario.domain.entity.Bien;
import com.udea.inventario.domain.entity.Reintegro;
import com.udea.inventario.domain.entity.ReintegroItem;
import com.udea.inventario.domain.entity.Responsable;
import com.udea.inventario.domain.enums.EstadoBien;
import com.udea.inventario.domain.enums.EstadoReintegro;
import com.udea.inventario.domain.enums.MotivoCustodia;
import com.udea.inventario.dto.CrearReintegroRequest;
import com.udea.inventario.dto.PaginaDTO;
import com.udea.inventario.dto.ReintegroDTO;
import com.udea.inventario.excel.ReintegroWriter;
import com.udea.inventario.excel.model.ReintegroExcelData;
import com.udea.inventario.exception.BusinessException;
import com.udea.inventario.exception.ResourceNotFoundException;
import com.udea.inventario.mapper.DomainMapper;
import com.udea.inventario.repository.BienRepository;
import com.udea.inventario.repository.ReintegroRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestiona el ciclo de vida de los reintegros de bienes con trazabilidad por ticket:
 * <ol>
 *   <li>Se genera el reintegro de bienes propios; quedan {@link EstadoBien#EN_REINTEGRO}
 *       y el reintegro en {@link EstadoReintegro#PENDIENTE_TICKET}.</li>
 *   <li>El responsable radica el caso en soluciones.udea.edu.co y obtiene un ticket.</li>
 *   <li>Al registrar el ticket, el reintegro pasa a REINTEGRADO y los bienes quedan
 *       {@link EstadoBien#REINTEGRADO}.</li>
 * </ol>
 * Solo se pueden reintegrar bienes propios y activos.
 */
@Service
public class ReintegroService {

    private static final Logger log = LoggerFactory.getLogger(ReintegroService.class);

    private final ResponsableService responsableService;
    private final BienRepository bienRepository;
    private final ReintegroRepository reintegroRepository;
    private final ReintegroWriter reintegroWriter;
    private final CustodiaService custodiaService;

    public ReintegroService(ResponsableService responsableService,
                            BienRepository bienRepository,
                            ReintegroRepository reintegroRepository,
                            ReintegroWriter reintegroWriter,
                            CustodiaService custodiaService) {
        this.responsableService = responsableService;
        this.bienRepository = bienRepository;
        this.reintegroRepository = reintegroRepository;
        this.reintegroWriter = reintegroWriter;
        this.custodiaService = custodiaService;
    }

    /**
     * Crea una solicitud de reintegro a partir de bienes propios y activos. Los bienes
     * quedan EN_REINTEGRO. El reintegro queda PENDIENTE_TICKET hasta que se formalice.
     */
    @Transactional
    public ReintegroDTO crear(Long responsableId, CrearReintegroRequest request) {
        Responsable responsable = responsableService.obtenerPorId(responsableId);
        List<Bien> bienesResponsable = new ArrayList<>(bienRepository.findByResponsableActualId(responsable.getId()));

        Reintegro reintegro = new Reintegro();
        reintegro.setResponsable(responsable);
        reintegro.setFechaSolicitud(request.fecha() == null ? LocalDate.now() : request.fecha());
        reintegro.setTelefono(limpiar(request.telefono()));
        reintegro.setUbicacionFisica(limpiar(request.ubicacionFisica()));
        reintegro.setEstado(EstadoReintegro.PENDIENTE_TICKET);

        for (String identificador : request.numerosInventario()) {
            Bien bien = bienesResponsable.stream()
                    .filter(b -> identificador.equals(b.getNumeroInventario())
                            || identificador.equals(b.getCodigoActivo()))
                    .filter(b -> b.getEstado() == EstadoBien.ACTIVO)
                    .findFirst()
                    .orElseThrow(() -> new BusinessException(
                            "El bien '%s' no está a su cargo o no está disponible"
                                    .formatted(identificador)));

            bien.setEstado(EstadoBien.EN_REINTEGRO);
            bienRepository.save(bien);
            bienesResponsable.remove(bien);
            bienesResponsable.remove(bien); // evitar seleccionar el mismo bien dos veces

            ReintegroItem item = new ReintegroItem();
            item.setBien(bien);
            item.setCodigoActivo(bien.getCodigoActivo());
            item.setNumeroInventario(bien.getNumeroInventario());
            item.setDescripcion(bien.getDescripcion());
            item.setMarca(bien.getMarca());
            item.setSerial(bien.getSerial());
            item.setUbicacion(bien.getUbicacion());
            reintegro.addItem(item);
        }

        Reintegro guardado = reintegroRepository.save(reintegro);
        log.info("Reintegro creado (id={}) de '{}' con {} bienes (pendiente de ticket)",
                guardado.getId(), responsable.getNombre(), guardado.getItems().size());
        return DomainMapper.toDto(guardado);
    }

    /** Historial de reintegros de la cuenta autenticada. */
    @Transactional(readOnly = true)
    public List<ReintegroDTO> historial(Long responsableId) {
        return reintegroRepository.findByResponsableIdOrderByCreatedAtDesc(responsableId).stream()
                .map(DomainMapper::toDto)
                .toList();
    }

    /** Historial de reintegros paginado, más recientes primero. */
    @Transactional(readOnly = true)
    public PaginaDTO<ReintegroDTO> historialPaginado(Long responsableId, int pagina, int tamano) {
        PageRequest pageable = PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.DESC, "createdAt"));
        return PaginaDTO.de(
                reintegroRepository.findByResponsableIdOrderByCreatedAtDesc(responsableId, pageable)
                        .map(DomainMapper::toDto));
    }

    /** Cuenta los reintegros que aún no tienen ticket registrado. */
    @Transactional(readOnly = true)
    public long contarPendientesTicket(Long responsableId) {
        return reintegroRepository.countByResponsableIdAndEstado(
                responsableId, EstadoReintegro.PENDIENTE_TICKET);
    }

    @Transactional(readOnly = true)
    public ReintegroDTO obtener(Long id, Long solicitanteId) {
        return DomainMapper.toDto(obtenerPropio(id, solicitanteId));
    }

    /**
     * Formaliza un reintegro registrando su número de ticket. El reintegro pasa a
     * REINTEGRADO y sus bienes quedan REINTEGRADOS (salen del inventario activo).
     */
    @Transactional
    public ReintegroDTO registrarTicket(Long id, Long solicitanteId, String numeroTicket) {
        Reintegro reintegro = obtenerPropio(id, solicitanteId);
        if (reintegro.getEstado() != EstadoReintegro.PENDIENTE_TICKET) {
            throw new BusinessException(
                    "Este reintegro ya no está pendiente de ticket (estado " + reintegro.getEstado() + ")");
        }

        reintegro.setNumeroTicket(numeroTicket.trim());
        reintegro.setEstado(EstadoReintegro.REINTEGRADO);
        reintegro.setFormalizadoAt(Instant.now());

        for (ReintegroItem item : reintegro.getItems()) {
            Bien bien = item.getBien();
            if (bien != null) {
                Responsable anterior = bien.getResponsableActual();
                bien.setEstado(EstadoBien.REINTEGRADO);
                bienRepository.save(bien);
                custodiaService.registrar(bien, anterior, anterior != null ? anterior : reintegro.getResponsable(),
                        MotivoCustodia.REINTEGRO,
                        reintegro.getId(),
                        reintegro.getNumeroTicket(),
                        "Reintegrado a División de Servicios Logísticos");
            }
        }

        log.info("Reintegro {} formalizado con ticket '{}': {} bienes reintegrados",
                id, numeroTicket, reintegro.getItems().size());
        return DomainMapper.toDto(reintegro);
    }

    /** Anula un reintegro pendiente y devuelve sus bienes a estado ACTIVO. */
    @Transactional
    public ReintegroDTO anular(Long id, Long solicitanteId) {
        Reintegro reintegro = obtenerPropio(id, solicitanteId);
        if (reintegro.getEstado() != EstadoReintegro.PENDIENTE_TICKET) {
            throw new BusinessException("Solo se puede anular un reintegro pendiente de ticket");
        }
        reintegro.setEstado(EstadoReintegro.ANULADO);
        for (ReintegroItem item : reintegro.getItems()) {
            Bien bien = item.getBien();
            if (bien != null && bien.getEstado() == EstadoBien.EN_REINTEGRO) {
                bien.setEstado(EstadoBien.ACTIVO);
                bienRepository.save(bien);
            }
        }
        log.info("Reintegro {} anulado; bienes devueltos a ACTIVO", id);
        return DomainMapper.toDto(reintegro);
    }

    /** Genera el documento Excel de un reintegro existente. */
    @Transactional(readOnly = true)
    public byte[] generarDocumento(Long id, Long solicitanteId) {
        Reintegro reintegro = obtenerPropio(id, solicitanteId);
        Responsable responsable = reintegro.getResponsable();

        List<ReintegroExcelData.Item> items = reintegro.getItems().stream()
                .map(this::toExcelItem)
                .toList();

        ReintegroExcelData data = new ReintegroExcelData(
                reintegro.getFechaSolicitud(),
                responsable.getNombre(),
                responsable.getCedula(),
                responsable.dependenciaParaDocumento(),
                responsable.getCentroCosto(),
                reintegro.getTelefono(),
                reintegro.getUbicacionFisica(),
                items);
        return reintegroWriter.write(data);
    }

    private Reintegro obtenerPropio(Long id, Long solicitanteId) {
        Reintegro reintegro = reintegroRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Reintegro", id));
        if (!reintegro.getResponsable().getId().equals(solicitanteId)) {
            throw new BusinessException("No tiene permisos sobre este reintegro");
        }
        return reintegro;
    }

    private ReintegroExcelData.Item toExcelItem(ReintegroItem item) {
        String[] activo = separarActivoFijo(item.getCodigoActivo());
        return new ReintegroExcelData.Item(
                activo[0], activo[1], item.getNumeroInventario(), item.getDescripcion(),
                item.getMarca(), item.getSerial(), item.getUbicacion(), 1);
    }

    /** Separa el código de activo {@code NNNN-S} en activo fijo y subnúmero. */
    private String[] separarActivoFijo(String codigoActivo) {
        if (codigoActivo == null) {
            return new String[]{"", ""};
        }
        int sep = codigoActivo.lastIndexOf('-');
        if (sep < 0) {
            return new String[]{codigoActivo, ""};
        }
        return new String[]{codigoActivo.substring(0, sep), codigoActivo.substring(sep + 1)};
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
