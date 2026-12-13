package com.udea.inventario.service;

import com.udea.inventario.domain.entity.Bien;
import com.udea.inventario.domain.entity.Responsable;
import com.udea.inventario.domain.entity.Traslado;
import com.udea.inventario.domain.entity.TrasladoItem;
import com.udea.inventario.domain.enums.EstadoBien;
import com.udea.inventario.domain.enums.EstadoTraslado;import com.udea.inventario.dto.CrearTrasladoRequest;
import com.udea.inventario.dto.PaginaDTO;
import com.udea.inventario.dto.TrasladoDTO;
import com.udea.inventario.excel.TrasladoWriter;
import com.udea.inventario.excel.model.TrasladoExcelData;
import com.udea.inventario.exception.BusinessException;
import com.udea.inventario.exception.ResourceNotFoundException;
import com.udea.inventario.mapper.DomainMapper;
import com.udea.inventario.repository.BienRepository;
import com.udea.inventario.repository.TrasladoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Gestiona el ciclo de vida de las solicitudes de traslado: creación a partir de los
 * bienes del responsable origen, generación del documento Excel y envío por correo.
 */
@Service
public class TrasladoService {

    private static final Logger log = LoggerFactory.getLogger(TrasladoService.class);

    private final TrasladoRepository trasladoRepository;
    private final BienRepository bienRepository;
    private final ResponsableService responsableService;
    private final TrasladoWriter trasladoWriter;
    private final NotificacionService notificacionService;

    public TrasladoService(TrasladoRepository trasladoRepository,
                           BienRepository bienRepository,
                           ResponsableService responsableService,
                           TrasladoWriter trasladoWriter,
                           NotificacionService notificacionService) {
        this.trasladoRepository = trasladoRepository;
        this.bienRepository = bienRepository;
        this.responsableService = responsableService;
        this.trasladoWriter = trasladoWriter;
        this.notificacionService = notificacionService;
    }

    /**
     * Crea una solicitud de traslado en estado BORRADOR cuyo origen es la cuenta
     * autenticada ({@code origenId}). Marca los bienes incluidos como
     * {@link EstadoBien#EN_TRASLADO} para evitar dobles asignaciones.
     */
    @Transactional
    public TrasladoDTO crear(Long origenId, CrearTrasladoRequest request) {
        Long destinoId = request.responsableDestinoId();

        // Si no se indica un responsable existente, crear uno nuevo con datos manuales
        if (destinoId == null) {
            if (request.destinoManual() == null || request.destinoManual().nombre() == null
                    || request.destinoManual().nombre().isBlank()) {
                throw new BusinessException("Debe indicar el responsable destino o proporcionar datos manuales");
            }
            Responsable nuevoDestino = crearResponsableManual(request.destinoManual());
            destinoId = nuevoDestino.getId();
        }

        String correo = request.correoDestino();
        if ((correo == null || correo.isBlank()) && request.destinoManual() != null) {
            correo = request.destinoManual().correo();
        }

        return DomainMapper.toDto(crearEntidad(origenId, destinoId,
                request.numero(), request.fecha(), correo,
                request.numerosInventario()));
    }

    /**
     * Crea un responsable a partir de datos manuales ingresados por el usuario.
     * Si ya existe uno con el mismo correo, lo reutiliza y actualiza sus datos.
     */
    private Responsable crearResponsableManual(CrearTrasladoRequest.DestinoManual datos) {
        String correo = datos.correo() != null ? datos.correo().trim().toLowerCase() : null;

        // Buscar por correo si se proporcionó
        if (correo != null && !correo.isBlank()) {
            var existente = responsableService.buscarPorCorreo(correo);
            if (existente.isPresent()) {
                Responsable resp = existente.get();
                // Actualizar datos si estaban vacíos
                if (resp.getCedula() == null && datos.cedula() != null) {
                    resp.setCedula(datos.cedula().trim());
                }
                if (resp.getUbicacion() == null && datos.ubicacion() != null) {
                    resp.setUbicacion(datos.ubicacion().trim());
                }
                return resp;
            }
        }

        Responsable nuevo = new Responsable();
        nuevo.setNombre(datos.nombre().trim());
        nuevo.setCedula(datos.cedula() != null ? datos.cedula().trim() : null);
        nuevo.setCorreo(correo);
        nuevo.setFacultad(datos.facultad() != null ? datos.facultad().trim() : null);
        nuevo.setDepartamento(datos.departamento() != null ? datos.departamento().trim() : null);
        nuevo.setUbicacion(datos.ubicacion() != null ? datos.ubicacion().trim() : null);
        nuevo.setCentroCosto(datos.centroCosto() != null ? datos.centroCosto().trim() : null);
        return responsableService.guardar(nuevo);
    }

    /**
     * Crea la solicitud de traslado y devuelve la entidad. Uso interno reutilizable
     * (p. ej. al generar un traslado a partir de una reclamación).
     */
    @Transactional
    public Traslado crearEntidad(Long origenId, Long destinoId, String numero, LocalDate fecha,
                                 String correoDestino, List<String> numerosInventario) {
        Responsable origen = responsableService.obtenerPorId(origenId);
        Responsable destino = responsableService.obtenerPorId(destinoId);

        if (origen.getId().equals(destino.getId())) {
            throw new BusinessException("El origen y el destino no pueden ser el mismo responsable");
        }

        Traslado traslado = new Traslado();
        traslado.setNumero(numero);
        traslado.setFechaSolicitud(fecha == null ? LocalDate.now() : fecha);
        traslado.setEstado(EstadoTraslado.BORRADOR);
        traslado.setOrigen(origen);
        traslado.setDestino(destino);

        if (StringUtils.hasText(correoDestino)) {
            destino.setCorreo(correoDestino.trim());
        }

        for (String numeroInventario : numerosInventario) {
            Bien bien = resolverBienDeOrigen(numeroInventario, origen);
            bien.setEstado(EstadoBien.EN_TRASLADO);
            bienRepository.save(bien);

            TrasladoItem item = new TrasladoItem();
            item.setBien(bien);
            item.setCodigoActivo(bien.getCodigoActivo());
            item.setNumeroInventario(bien.getNumeroInventario());
            item.setDescripcion(bien.getDescripcion());
            item.setCantidad(1);
            traslado.addItem(item);
        }

        Traslado guardado = trasladoRepository.save(traslado);
        log.info("Traslado creado (id={}) de '{}' a '{}' con {} bienes",
                guardado.getId(), origen.getNombre(), destino.getNombre(), guardado.getItems().size());
        return guardado;
    }

    /** Genera el documento Excel del traslado sin alterar su estado. */
    @Transactional(readOnly = true)
    public byte[] generarDocumento(Long trasladoId, Long solicitanteId) {
        Traslado traslado = obtenerEntidad(trasladoId);
        verificarParticipante(traslado, solicitanteId);
        return trasladoWriter.write(toExcelData(traslado));
    }

    /**
     * Genera el documento de traslado y lo envía por correo al responsable destino,
     * dejando la solicitud en estado ENVIADO. Solo el origen puede enviarlo.
     */
    @Transactional
    public TrasladoDTO enviar(Long trasladoId, Long solicitanteId) {
        Traslado traslado = obtenerEntidad(trasladoId);
        if (!traslado.getOrigen().getId().equals(solicitanteId)) {
            throw new BusinessException("Solo el responsable origen puede enviar este traslado");
        }
        if (traslado.getEstado() == EstadoTraslado.COMPLETADO
                || traslado.getEstado() == EstadoTraslado.ANULADO) {
            throw new BusinessException("No se puede enviar un traslado en estado " + traslado.getEstado());
        }

        Responsable destino = traslado.getDestino();
        if (!StringUtils.hasText(destino.getCorreo())) {
            throw new BusinessException(
                    "El responsable destino no tiene correo registrado; no es posible enviar el traslado");
        }

        byte[] documento = trasladoWriter.write(toExcelData(traslado));
        String archivo = "Traslado_%s.xlsx".formatted(
                traslado.getNumero() == null ? traslado.getId() : traslado.getNumero());

        notificacionService.enviarDocumento(
                destino.getCorreo(),
                "Solicitud de traslado de bienes",
                """
                Cordial saludo, %s.

                Adjunto encontrará la solicitud de traslado de bienes de %s.
                Por favor verifique los bienes relacionados y actualice su inventario.
                """.formatted(destino.getNombre(), traslado.getOrigen().getNombre()),
                archivo, documento);

        traslado.setEstado(EstadoTraslado.ENVIADO);
        traslado.setEnviadoAt(Instant.now());
        log.info("Traslado {} enviado a '{}' ({})", traslado.getId(), destino.getNombre(), destino.getCorreo());
        return DomainMapper.toDto(traslado);
    }

    @Transactional(readOnly = true)
    public TrasladoDTO obtener(Long trasladoId, Long responsableId) {
        return DomainMapper.toDto(obtenerEntidad(trasladoId), responsableId);
    }

    @Transactional(readOnly = true)
    public TrasladoDTO obtener(Long trasladoId) {
        return DomainMapper.toDto(obtenerEntidad(trasladoId));
    }

    /** Lista los traslados en los que la cuenta participa como origen o destino. */
    @Transactional(readOnly = true)
    public List<TrasladoDTO> listarDeResponsable(Long responsableId) {
        return trasladoRepository.findByOrigenIdOrDestinoIdOrderByCreatedAtDesc(
                        responsableId, responsableId).stream()
                .map(DomainMapper::toDto)
                .toList();
    }

    /** Lista los traslados paginados del responsable, ordenados por más reciente primero. */
    @Transactional(readOnly = true)
    public PaginaDTO<TrasladoDTO> listarDeResponsablePaginado(
            Long responsableId, int pagina, int tamano, String rol, boolean soloHistorial) {

        PageRequest pageable = PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.DESC, "createdAt"));

        // Estados a incluir según la pestaña
        List<EstadoTraslado> estados = soloHistorial
                ? List.of(EstadoTraslado.COMPLETADO, EstadoTraslado.ANULADO)
                : List.of(EstadoTraslado.BORRADOR, EstadoTraslado.ENVIADO);

        Page<Traslado> resultado = switch (rol == null ? "" : rol.toUpperCase()) {
            case "ORIGEN" -> trasladoRepository
                    .findByOrigenIdAndEstadoInOrderByCreatedAtDesc(responsableId, estados, pageable);
            case "DESTINO" -> trasladoRepository
                    .findByDestinoIdAndEstadoInOrderByCreatedAtDesc(responsableId, estados, pageable);
            default -> trasladoRepository
                    .findByOrigenIdOrDestinoIdAndEstadoInOrderByCreatedAtDesc(
                            responsableId, responsableId, estados, pageable);
        };
        return PaginaDTO.de(resultado.map(DomainMapper::toDto));
    }

    private Traslado obtenerEntidad(Long id) {
        return trasladoRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Traslado", id));
    }

    /** Verifica que el solicitante sea origen o destino del traslado. */
    private void verificarParticipante(Traslado traslado, Long responsableId) {
        boolean participa = traslado.getOrigen().getId().equals(responsableId)
                || traslado.getDestino().getId().equals(responsableId);
        if (!participa) {
            throw new BusinessException("No tiene permisos sobre este traslado");
        }
    }

    private Bien resolverBienDeOrigen(String identificador, Responsable origen) {
        List<Bien> bienes = bienRepository.findByResponsableActualId(origen.getId());
        return bienes.stream()
                .filter(b -> identificador.equals(b.getNumeroInventario())
                        || identificador.equals(b.getCodigoActivo()))
                .findFirst()
                .orElseThrow(() -> new BusinessException(
                        "El bien '%s' no está a cargo de %s"
                                .formatted(identificador, origen.getNombre())));
    }

    private TrasladoExcelData toExcelData(Traslado traslado) {
        TrasladoExcelData.Parte origen = toParte(traslado.getOrigen());
        TrasladoExcelData.Parte destino = toParte(traslado.getDestino());
        List<TrasladoExcelData.Item> items = traslado.getItems().stream()
                .map(i -> new TrasladoExcelData.Item(
                        i.getCodigoActivo(), i.getNumeroInventario(),
                        i.getCantidad(), i.getDescripcion()))
                .toList();
        return new TrasladoExcelData(traslado.getNumero(), traslado.getFechaSolicitud(), origen, destino, items);
    }

    private TrasladoExcelData.Parte toParte(Responsable r) {
        return new TrasladoExcelData.Parte(
                r.getNombre(), r.getCedula(), r.getUbicacion(),
                r.getCentroCosto(), r.dependenciaParaDocumento(), r.getCorreo());
    }
}
