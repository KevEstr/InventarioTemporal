package com.udea.inventario.service;

import com.udea.inventario.domain.entity.Bien;
import com.udea.inventario.domain.entity.Reclamacion;
import com.udea.inventario.domain.entity.ReclamacionItem;
import com.udea.inventario.domain.entity.Responsable;
import com.udea.inventario.domain.entity.Traslado;
import com.udea.inventario.domain.enums.EstadoReclamacion;
import com.udea.inventario.dto.CrearReclamacionRequest;
import com.udea.inventario.dto.PaginaDTO;
import com.udea.inventario.dto.ReclamacionDTO;
import com.udea.inventario.dto.TrasladoDTO;
import com.udea.inventario.exception.BusinessException;
import com.udea.inventario.exception.ResourceNotFoundException;
import com.udea.inventario.mapper.DomainMapper;
import com.udea.inventario.repository.BienRepository;
import com.udea.inventario.repository.ReclamacionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Gestiona las reclamaciones: el aviso que hace una persona (la cuenta autenticada)
 * indicando que tiene bienes que figuran a nombre de otro responsable. Es el eslabón
 * que permite que el origen sepa qué trasladar y a quién.
 */
@Service
public class ReclamacionService {

    private static final Logger log = LoggerFactory.getLogger(ReclamacionService.class);

    private final ReclamacionRepository reclamacionRepository;
    private final BienRepository bienRepository;
    private final ResponsableService responsableService;
    private final TrasladoService trasladoService;
    private final NotificacionService notificacionService;

    public ReclamacionService(ReclamacionRepository reclamacionRepository,
                              BienRepository bienRepository,
                              ResponsableService responsableService,
                              TrasladoService trasladoService,
                              NotificacionService notificacionService) {
        this.reclamacionRepository = reclamacionRepository;
        this.bienRepository = bienRepository;
        this.responsableService = responsableService;
        this.trasladoService = trasladoService;
        this.notificacionService = notificacionService;
    }

    /**
     * Crea una reclamación dirigida al responsable origen, en nombre de la cuenta
     * autenticada ({@code reclamanteId}). Cada bien reclamado debe figurar actualmente
     * a cargo del origen.
     */
    @Transactional
    public ReclamacionDTO crear(Long reclamanteId, CrearReclamacionRequest request) {
        if (reclamanteId.equals(request.responsableOrigenId())) {
            throw new BusinessException("No puede reclamarse bienes a sí mismo");
        }
        Responsable origen = responsableService.obtenerPorId(request.responsableOrigenId());
        Responsable reclamante = responsableService.obtenerPorId(reclamanteId);

        Reclamacion reclamacion = new Reclamacion();
        reclamacion.setResponsableOrigen(origen);
        reclamacion.setReclamante(reclamante);
        reclamacion.setReclamanteNombre(reclamante.getNombre());
        reclamacion.setReclamanteCedula(reclamante.getCedula());
        reclamacion.setReclamanteCorreo(reclamante.getCorreo());
        reclamacion.setReclamanteUbicacion(reclamante.getUbicacion());
        reclamacion.setObservaciones(limpiar(request.observaciones()));
        reclamacion.setEstado(EstadoReclamacion.PENDIENTE);

        List<Bien> bienesOrigen = bienRepository.findByResponsableActualId(origen.getId());
        for (String numeroInventario : request.numerosInventario()) {
            Bien bien = bienesOrigen.stream()
                    .filter(b -> numeroInventario.equals(b.getNumeroInventario()))
                    .findFirst()
                    .orElseThrow(() -> new BusinessException(
                            "El bien con número de inventario '%s' no figura a nombre de %s"
                                    .formatted(numeroInventario, origen.getNombre())));

            ReclamacionItem item = new ReclamacionItem();
            item.setBien(bien);
            item.setCodigoActivo(bien.getCodigoActivo());
            item.setNumeroInventario(bien.getNumeroInventario());
            item.setDescripcion(bien.getDescripcion());
            reclamacion.addItem(item);
        }

        Reclamacion guardada = reclamacionRepository.save(reclamacion);
        notificarOrigen(origen, guardada);

        log.info("Reclamación creada (id={}): '{}' reclama {} bien(es) a '{}'",
                guardada.getId(), guardada.getReclamanteNombre(),
                guardada.getItems().size(), origen.getNombre());
        return DomainMapper.toDto(guardada);
    }

    /** Reclamaciones recibidas por la cuenta autenticada (como responsable origen). */
    @Transactional(readOnly = true)
    public List<ReclamacionDTO> recibidas(Long responsableId) {
        return reclamacionRepository
                .findByResponsableOrigenIdOrderByCreatedAtDesc(responsableId)
                .stream()
                .map(DomainMapper::toDto)
                .toList();
    }

    /** Reclamaciones PENDIENTES recibidas paginadas, más recientes primero. */
    @Transactional(readOnly = true)
    public PaginaDTO<ReclamacionDTO> recibidasPaginado(Long responsableId, int pagina, int tamano) {
        PageRequest pageable = PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.DESC, "createdAt"));
        return PaginaDTO.de(
                reclamacionRepository
                        .findByResponsableOrigenIdAndEstadoOrderByCreatedAtDesc(
                                responsableId, EstadoReclamacion.PENDIENTE, pageable)
                        .map(DomainMapper::toDto));
    }

    @Transactional(readOnly = true)
    public long contarPendientes(Long responsableId) {
        return reclamacionRepository.countByResponsableOrigenIdAndEstado(
                responsableId, EstadoReclamacion.PENDIENTE);
    }

    @Transactional(readOnly = true)
    public ReclamacionDTO obtener(Long id) {
        return DomainMapper.toDto(obtenerEntidad(id));
    }

    /**
     * Genera la solicitud de traslado a partir de una reclamación pendiente: el origen
     * es el responsable de la reclamación (que debe ser la cuenta autenticada) y el
     * destino es quien reclamó. La reclamación queda ATENDIDA y enlazada al traslado.
     */
    @Transactional
    public TrasladoDTO generarTraslado(Long reclamacionId, Long solicitanteId, String numero) {
        Reclamacion reclamacion = obtenerEntidad(reclamacionId);
        if (!reclamacion.getResponsableOrigen().getId().equals(solicitanteId)) {
            throw new BusinessException("Solo el responsable origen puede atender esta reclamación");
        }
        if (reclamacion.getEstado() != EstadoReclamacion.PENDIENTE) {
            throw new BusinessException("Solo se puede generar traslado de una reclamación pendiente");
        }
        if (reclamacion.getReclamante() == null) {
            throw new BusinessException("La reclamación no tiene un reclamante válido");
        }

        List<String> numeros = reclamacion.getItems().stream()
                .map(ReclamacionItem::getNumeroInventario)
                .toList();

        Traslado traslado = trasladoService.crearEntidad(
                reclamacion.getResponsableOrigen().getId(),
                reclamacion.getReclamante().getId(),
                numero, null, reclamacion.getReclamanteCorreo(), numeros);

        reclamacion.setTraslado(traslado);
        reclamacion.setEstado(EstadoReclamacion.ATENDIDA);
        reclamacion.setAtendidaAt(Instant.now());

        log.info("Reclamación {} atendida: traslado {} generado hacia '{}'",
                reclamacionId, traslado.getId(), reclamacion.getReclamante().getNombre());
        return DomainMapper.toDto(traslado);
    }

    @Transactional
    public ReclamacionDTO rechazar(Long reclamacionId, Long solicitanteId) {
        Reclamacion reclamacion = obtenerEntidad(reclamacionId);
        if (!reclamacion.getResponsableOrigen().getId().equals(solicitanteId)) {
            throw new BusinessException("Solo el responsable origen puede rechazar esta reclamación");
        }
        if (reclamacion.getEstado() != EstadoReclamacion.PENDIENTE) {
            throw new BusinessException("Solo se puede rechazar una reclamación pendiente");
        }
        reclamacion.setEstado(EstadoReclamacion.RECHAZADA);
        return DomainMapper.toDto(reclamacion);
    }

    private void notificarOrigen(Responsable origen, Reclamacion reclamacion) {
        if (origen.getCorreo() == null || origen.getCorreo().isBlank()) {
            return;
        }
        try {
            notificacionService.enviarDocumento(
                    origen.getCorreo(),
                    "Nueva reclamación de bienes a su nombre",
                    """
                    Cordial saludo, %s.

                    %s ha reportado que tiene en su poder %d bien(es) que figuran a su nombre.
                    Ingrese al Sistema de Inventarios para revisar la reclamación y generar el
                    traslado correspondiente.
                    """.formatted(origen.getNombre(), reclamacion.getReclamanteNombre(),
                            reclamacion.getItems().size()),
                    null, null);
        } catch (RuntimeException ex) {
            // La notificación es complementaria: su fallo no debe abortar la reclamación.
            log.warn("No se pudo notificar al origen '{}' sobre la reclamación: {}",
                    origen.getNombre(), ex.getMessage());
        }
    }

    private Reclamacion obtenerEntidad(Long id) {
        return reclamacionRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Reclamación", id));
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
