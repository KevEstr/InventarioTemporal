package com.udea.inventario.service;

import com.udea.inventario.domain.entity.Bien;
import com.udea.inventario.domain.entity.Responsable;
import com.udea.inventario.domain.entity.Traslado;
import com.udea.inventario.domain.entity.TrasladoItem;
import com.udea.inventario.domain.enums.EstadoBien;
import com.udea.inventario.domain.enums.EstadoTraslado;
import com.udea.inventario.domain.enums.MotivoCustodia;
import com.udea.inventario.dto.BienDTO;
import com.udea.inventario.dto.CandidatoCruceDTO;
import com.udea.inventario.dto.CargaInventarioResultDTO;
import com.udea.inventario.dto.ConfirmarCruceRequest;
import com.udea.inventario.excel.ControlBienesReader;
import com.udea.inventario.excel.model.BienExcel;
import com.udea.inventario.excel.model.ClaveBien;
import com.udea.inventario.excel.model.ControlBienesExcel;
import com.udea.inventario.exception.BusinessException;
import com.udea.inventario.exception.ResourceNotFoundException;
import com.udea.inventario.mapper.DomainMapper;
import com.udea.inventario.repository.AvisoReintegroRepository;
import com.udea.inventario.repository.BienRepository;
import com.udea.inventario.repository.TrasladoRepository;
import com.udea.inventario.util.Levenshtein;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Servicio central del flujo de inventario.
 *
 * <p>Carga el «Control de Bienes» de un responsable, sincroniza los bienes y ejecuta
 * dos fases de cruce automático:</p>
 * <ol>
 *   <li><strong>Cruce exacto</strong>: si el código de activo y el número de inventario
 *       coinciden exactamente (normalizado) con los del traslado, se completa
 *       automáticamente.</li>
 *   <li><strong>Cruce aproximado (fuzzy)</strong>: para los ítems que no tuvieron match
 *       exacto, busca el bien más similar en el Excel usando distancia de Levenshtein.
 *       Si la distancia combinada está dentro del umbral, se devuelve como candidato
 *       para que el usuario confirme o rechace manualmente.</li>
 * </ol>
 */
@Service
public class InventarioService {

    private static final Logger log = LoggerFactory.getLogger(InventarioService.class);

    /**
     * Distancia máxima (Levenshtein) permitida en cada campo para considerar
     * que dos códigos son "similares". Cubre: un dígito extra/faltante, un guion
     * mal puesto, o un carácter cambiado.
     */
    private static final int UMBRAL_DISTANCIA = 2;

    private final ControlBienesReader controlBienesReader;
    private final ResponsableService responsableService;
    private final BienRepository bienRepository;
    private final TrasladoRepository trasladoRepository;
    private final AvisoReintegroRepository avisoReintegroRepository;
    private final CustodiaService custodiaService;

    public InventarioService(ControlBienesReader controlBienesReader,
                             ResponsableService responsableService,
                             BienRepository bienRepository,
                             TrasladoRepository trasladoRepository,
                             AvisoReintegroRepository avisoReintegroRepository,
                             CustodiaService custodiaService) {
        this.controlBienesReader = controlBienesReader;
        this.responsableService = responsableService;
        this.bienRepository = bienRepository;
        this.trasladoRepository = trasladoRepository;
        this.avisoReintegroRepository = avisoReintegroRepository;
        this.custodiaService = custodiaService;
    }

    // -------------------------------------------------------------------------
    // Carga principal
    // -------------------------------------------------------------------------

    /**
     * Carga (o actualiza) el inventario del responsable indicado a partir de un
     * archivo Excel «Control de Bienes».
     *
     * <p>Ejecuta el cruce exacto, luego el fuzzy sobre los traslados que no pudieron
     * completarse, y finalmente sincroniza los bienes del archivo.</p>
     */
    @Transactional
    public CargaInventarioResultDTO cargarControlBienes(Long responsableId, java.io.InputStream excel) {
        ControlBienesExcel data = controlBienesReader.read(excel);

        Responsable responsable = responsableService.obtenerPorId(responsableId);
        responsableService.completarDatosDesdeInventario(
                responsableId, data.cedula(), data.codigoEmpleado(),
                data.dependencia(), data.centroCosto());

        // Índice de bienes del Excel por clave normalizada para acceso O(1).
        Map<String, BienExcel> indiceExcel = indexarPorClave(data.bienes());

        // 1) Cruce exacto: completa traslados cuyos ítems aparecen idénticos en el Excel.
        List<Traslado> pendientes = trasladoRepository.findEnviadosByDestino(responsable.getId());
        List<CargaInventarioResultDTO.TrasladoCompletadoDTO> completados = new ArrayList<>();
        Set<Long> trasladosYaCompletados = new HashSet<>();

        for (Traslado traslado : pendientes) {
            int transferidos = cruzarExacto(traslado, indiceExcel, responsable);
            if (transferidos == traslado.getItems().size() && !traslado.getItems().isEmpty()) {
                traslado.setEstado(EstadoTraslado.COMPLETADO);
                traslado.setCompletadoAt(Instant.now());
                trasladosYaCompletados.add(traslado.getId());
                completados.add(new CargaInventarioResultDTO.TrasladoCompletadoDTO(
                        traslado.getId(), traslado.getNumero(),
                        traslado.getOrigen().getNombre(), traslado.getDestino().getNombre(),
                        transferidos));
                log.info("Traslado {} completado (cruce exacto): {} bienes → '{}'",
                        traslado.getNumero(), transferidos, responsable.getNombre());
            }
        }

        // 2) Cruce fuzzy: solo sobre traslados que no se completaron exactamente.
        List<CandidatoCruceDTO> candidatos = new ArrayList<>();
        for (Traslado traslado : pendientes) {
            if (trasladosYaCompletados.contains(traslado.getId())) {
                continue;
            }
            List<CandidatoCruceDTO.ParCandidatoDTO> pares =
                    buscarCandidatosFuzzy(traslado, indiceExcel);
            if (!pares.isEmpty()) {
                candidatos.add(new CandidatoCruceDTO(
                        traslado.getId(), traslado.getNumero(),
                        traslado.getOrigen().getNombre(), traslado.getDestino().getNombre(),
                        pares));
            }
        }

        // 3) Sincronizar bienes del archivo con la base de datos.
        int nuevos = 0;
        int actualizados = 0;
        for (BienExcel bienExcel : data.bienes()) {
            if (sincronizarBien(bienExcel, responsable)) {
                nuevos++;
            } else {
                actualizados++;
            }
        }

        log.info("Inventario cargado para '{}' (id {}): {} leídos, {} nuevos, {} actualizados, "
                        + "{} traslados completados, {} candidatos fuzzy",
                responsable.getNombre(), responsable.getId(),
                data.bienes().size(), nuevos, actualizados,
                completados.size(), candidatos.size());

        return new CargaInventarioResultDTO(
                DomainMapper.toDto(responsable),
                data.bienes().size(), nuevos, actualizados,
                completados, candidatos);
    }

    // -------------------------------------------------------------------------
    // Confirmación manual de cruce aproximado
    // -------------------------------------------------------------------------

    /**
     * El usuario confirma que un conjunto de pares aproximados corresponden al mismo
     * bien. Se reasigna la propiedad de cada ítem confirmado y, si todos los ítems
     * del traslado quedan cubiertos, el traslado pasa a COMPLETADO.
     *
     * <p>Seguridad: el responsable autenticado debe ser el destino del traslado.</p>
     *
     * @return resumen del traslado si quedó completado, {@code null} si aún quedan ítems pendientes
     */
    @Transactional
    public CargaInventarioResultDTO.TrasladoCompletadoDTO confirmarCruce(
            Long responsableId, ConfirmarCruceRequest request) {

        Traslado traslado = trasladoRepository.findById(request.trasladoId())
                .orElseThrow(() -> ResourceNotFoundException.of("Traslado", request.trasladoId()));

        if (!traslado.getDestino().getId().equals(responsableId)) {
            throw new BusinessException("Solo el destino del traslado puede confirmar el cruce");
        }
        if (traslado.getEstado() != EstadoTraslado.ENVIADO) {
            throw new BusinessException("El traslado no está en estado ENVIADO");
        }

        Responsable responsable = responsableService.obtenerPorId(responsableId);

        // Índice de pares por itemTrasladoId para acceso O(1).
        Map<Long, ConfirmarCruceRequest.ParConfirmadoDTO> decisionPorItem = new HashMap<>();
        for (ConfirmarCruceRequest.ParConfirmadoDTO par : request.pares()) {
            decisionPorItem.put(par.itemTrasladoId(), par);
        }

        int transferidos = 0;
        for (TrasladoItem item : traslado.getItems()) {
            ConfirmarCruceRequest.ParConfirmadoDTO par = decisionPorItem.get(item.getId());
            if (par == null || !par.confirmado()) {
                continue; // ítem no incluido en esta petición, o rechazado por el usuario
            }
            // Buscar el bien real por los códigos que el usuario confirmó.
            Bien bien = bienRepository
                    .findByCodigoActivoAndNumeroInventario(
                            par.codigoActivoExcel().trim().toUpperCase(),
                            par.numeroInventarioExcel() == null
                                    ? null
                                    : par.numeroInventarioExcel().trim().toUpperCase())
                    .orElseThrow(() -> new BusinessException(
                            "No se encontró el bien con código " + par.codigoActivoExcel()));

            // Reasignar el ítem al bien confirmado.
            item.setBien(bien);
            item.setCodigoActivo(bien.getCodigoActivo());
            item.setNumeroInventario(bien.getNumeroInventario());

            if (reasignarPropiedad(bien, responsable,
                    traslado.getId(), traslado.getNumero(), "Cruce manual confirmado por " + responsable.getNombre())) {
                transferidos++;
            }
            log.info("Cruce manual confirmado: ítem {} → bien {} por responsable '{}'",
                    item.getId(), bien.getCodigoActivo(), responsable.getNombre());
        }

        // El traslado se completa cuando el usuario tomó decisión explícita sobre
        // todos los ítems candidatos. Los rechazados cierran el traslado igual —
        // el usuario ya decidió conscientemente que no son el mismo bien.
        // Un ítem "ya decidido" es: confirmado en esta llamada, o ya transferido
        // previamente (cruce exacto en la carga inicial).
        long itemsSinDecision = traslado.getItems().stream()
                .filter(item -> {
                    if (decisionPorItem.containsKey(item.getId())) {
                        return false; // tiene decisión en esta llamada
                    }
                    boolean yaTransferido = item.getBien() != null
                            && item.getBien().getResponsableActual() != null
                            && item.getBien().getResponsableActual().getId().equals(responsableId);
                    return !yaTransferido;
                })
                .count();

        if (itemsSinDecision == 0 && !traslado.getItems().isEmpty()) {
            traslado.setEstado(EstadoTraslado.COMPLETADO);
            traslado.setCompletadoAt(Instant.now());
            log.info("Traslado {} completado (cruce manual): {} bienes transferidos, {} rechazados → '{}'",
                    traslado.getNumero(), transferidos,
                    traslado.getItems().size() - transferidos, responsable.getNombre());
            return new CargaInventarioResultDTO.TrasladoCompletadoDTO(
                    traslado.getId(), traslado.getNumero(),
                    traslado.getOrigen().getNombre(), traslado.getDestino().getNombre(),
                    transferidos);
        }

        return null; // traslado sigue ENVIADO, quedan ítems sin decisión
    }

    // -------------------------------------------------------------------------
    // Consultas
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<BienDTO> bienesDeResponsable(Long responsableId) {
        Responsable responsable = responsableService.obtenerPorId(responsableId);
        return bienRepository.findByResponsableActualId(responsable.getId()).stream()
                .map(DomainMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BienDTO> buscarPorNumeroInventario(String numeroInventario) {
        return bienRepository.findByNumeroInventario(numeroInventario.trim()).stream()
                .map(DomainMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BienDTO> buscar(String termino, Long solicitanteId) {
        String q = termino.trim();
        if (q.isEmpty()) {
            return List.of();
        }
        List<Bien> bienes = bienRepository.buscarPorTermino(q);
        if (bienes.isEmpty()) {
            return List.of();
        }
        Set<Long> notificados = avisoReintegroRepository
                .findBienIdsNotificadosPorReportante(solicitanteId);
        return bienes.stream()
                .map(b -> DomainMapper.toDto(b, notificados.contains(b.getId())))
                .toList();
    }

    @Transactional
    public BienDTO actualizarTenedor(Long responsableId, Long bienId,
                                     String nombre, String ubicacion) {
        Bien bien = bienRepository.findById(bienId)
                .orElseThrow(() -> ResourceNotFoundException.of("Bien", bienId));
        if (!bien.getResponsableActual().getId().equals(responsableId)) {
            throw new BusinessException(
                    "Solo el responsable del bien puede actualizar esta información");
        }
        bien.setTenedorNombre(nombre == null || nombre.isBlank() ? null : nombre.trim());
        bien.setTenedorUbicacion(ubicacion == null || ubicacion.isBlank() ? null : ubicacion.trim());
        bienRepository.save(bien);
        return DomainMapper.toDto(bien);
    }

    // -------------------------------------------------------------------------
    // Lógica interna
    // -------------------------------------------------------------------------

    /**
     * Intenta cruzar exactamente los ítems del traslado con el índice del Excel.
     * Devuelve cuántos ítems fueron transferidos.
     */
    private int cruzarExacto(Traslado traslado, Map<String, BienExcel> indiceExcel,
                              Responsable responsable) {
        int transferidos = 0;
        for (TrasladoItem item : traslado.getItems()) {
            String clave = ClaveBien.of(item.getCodigoActivo(), item.getNumeroInventario());
            if (indiceExcel.containsKey(clave) && reasignarPropiedad(
                    item.getBien(), responsable,
                    traslado.getId(), traslado.getNumero(), null)) {
                transferidos++;
            }
        }
        return transferidos;
    }

    /**
     * Para cada ítem del traslado que no tuvo match exacto, busca el bien más similar
     * en el Excel usando distancia de Levenshtein. Solo genera candidato si la
     * distancia combinada (código + inventario) está dentro del umbral.
     *
     * <p>Complejidad: O(items × bienesExcel) — acotado porque solo opera sobre
     * traslados sin match exacto y los bienes del Excel del usuario.</p>
     */
    private List<CandidatoCruceDTO.ParCandidatoDTO> buscarCandidatosFuzzy(
            Traslado traslado, Map<String, BienExcel> indiceExcel) {

        List<BienExcel> bienesExcel = new ArrayList<>(indiceExcel.values());
        List<CandidatoCruceDTO.ParCandidatoDTO> pares = new ArrayList<>();

        for (TrasladoItem item : traslado.getItems()) {
            String claveExacta = ClaveBien.of(item.getCodigoActivo(), item.getNumeroInventario());
            if (indiceExcel.containsKey(claveExacta)) {
                continue; // ya tuvo match exacto, no necesita fuzzy
            }

            String codTraslado = normalizar(item.getCodigoActivo());
            String invTraslado = normalizar(item.getNumeroInventario());

            BienExcel mejor = null;
            int mejorDistCodigo = Integer.MAX_VALUE;
            int mejorDistInventario = Integer.MAX_VALUE;

            for (BienExcel candidato : bienesExcel) {
                String codExcel = normalizar(candidato.codigoActivo());
                String invExcel = normalizar(candidato.numeroInventario());

                int distCodigo = Levenshtein.distancia(codTraslado, codExcel);
                int distInventario = Levenshtein.distancia(invTraslado, invExcel);

                // Ambos campos deben estar dentro del umbral para ser candidato.
                if (distCodigo <= UMBRAL_DISTANCIA && distInventario <= UMBRAL_DISTANCIA) {
                    // Preferir el candidato con menor distancia combinada.
                    if (mejor == null
                            || (distCodigo + distInventario) < (mejorDistCodigo + mejorDistInventario)) {
                        mejor = candidato;
                        mejorDistCodigo = distCodigo;
                        mejorDistInventario = distInventario;
                    }
                }
            }

            if (mejor != null) {
                pares.add(new CandidatoCruceDTO.ParCandidatoDTO(
                        item.getId(),
                        item.getCodigoActivo(),
                        item.getNumeroInventario(),
                        item.getDescripcion(),
                        mejor.codigoActivo(),
                        mejor.numeroInventario(),
                        mejor.descripcion(),
                        mejorDistCodigo,
                        mejorDistInventario));
                log.debug("Candidato fuzzy encontrado para ítem {}: traslado='{}|{}' excel='{}|{}' dist={}/{}",
                        item.getId(),
                        codTraslado, invTraslado,
                        normalizar(mejor.codigoActivo()), normalizar(mejor.numeroInventario()),
                        mejorDistCodigo, mejorDistInventario);
            }
        }
        return pares;
    }

    /** Construye un mapa clave-normalizada → BienExcel para acceso O(1). */
    private Map<String, BienExcel> indexarPorClave(List<BienExcel> bienes) {
        Map<String, BienExcel> indice = new HashMap<>(bienes.size() * 2);
        for (BienExcel bien : bienes) {
            indice.put(bien.claveNegocio(), bien);
        }
        return indice;
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase();
    }

    private boolean reasignarPropiedad(Bien bien, Responsable nuevoResponsable) {
        return reasignarPropiedad(bien, nuevoResponsable, null, null, null);
    }

    private boolean reasignarPropiedad(Bien bien, Responsable nuevoResponsable,
                                        Long documentoId, String documentoRef, String obs) {
        if (bien == null) {
            return false;
        }
        Responsable anterior = bien.getResponsableActual();
        bien.setResponsableActual(nuevoResponsable);
        bien.setEstado(EstadoBien.ACTIVO);
        bienRepository.save(bien);
        custodiaService.registrar(bien, anterior, nuevoResponsable,
                MotivoCustodia.TRASLADO, documentoId, documentoRef, obs);
        return true;
    }

    private boolean sincronizarBien(BienExcel bienExcel, Responsable responsable) {
        return bienRepository
                .findByCodigoActivoAndNumeroInventario(
                        bienExcel.codigoActivo(), bienExcel.numeroInventario())
                .map(existente -> {
                    actualizarDatos(existente, bienExcel);
                    if (puedeReasignarse(existente, responsable)) {
                        Responsable anterior = existente.getResponsableActual();
                        boolean esNuevoResponsable = anterior == null
                                || !anterior.getId().equals(responsable.getId());
                        existente.setResponsableActual(responsable);
                        existente.setEstado(EstadoBien.ACTIVO);
                        bienRepository.save(existente);
                        // Solo registrar custodia si hubo cambio real de responsable
                        if (esNuevoResponsable) {
                            custodiaService.registrar(existente, anterior, responsable,
                                    MotivoCustodia.CARGA_INICIAL, null, null, "Reasignado por carga de inventario");
                        }
                    } else {
                        bienRepository.save(existente);
                    }
                    return false;
                })
                .orElseGet(() -> {
                    Bien nuevo = new Bien();
                    nuevo.setCodigoActivo(bienExcel.codigoActivo());
                    nuevo.setNumeroInventario(bienExcel.numeroInventario());
                    actualizarDatos(nuevo, bienExcel);
                    nuevo.setResponsableActual(responsable);
                    nuevo.setEstado(EstadoBien.ACTIVO);
                    bienRepository.save(nuevo);
                    // Primer registro del bien: custodia inicial sin responsable anterior
                    custodiaService.registrar(nuevo, null, responsable,
                            MotivoCustodia.CARGA_INICIAL, null, null, null);
                    return true;
                });
    }

    private boolean puedeReasignarse(Bien bien, Responsable responsable) {
        boolean yaEsSuyo = bien.getResponsableActual() != null
                && bien.getResponsableActual().getId().equals(responsable.getId());
        return yaEsSuyo || bien.getEstado() == EstadoBien.ACTIVO;
    }

    private void actualizarDatos(Bien bien, BienExcel src) {
        bien.setDescripcion(src.descripcion());
        bien.setMarca(src.marca());
        bien.setSerial(src.serial());
        bien.setUbicacion(src.ubicacion());
        bien.setCentroCosto(src.centroCosto());
    }
}
