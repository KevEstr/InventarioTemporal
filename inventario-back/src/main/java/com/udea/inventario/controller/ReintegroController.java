package com.udea.inventario.controller;

import com.udea.inventario.dto.CrearReintegroRequest;
import com.udea.inventario.dto.PaginaDTO;
import com.udea.inventario.dto.RegistrarTicketRequest;
import com.udea.inventario.dto.ReintegroDTO;
import com.udea.inventario.security.CurrentUser;
import com.udea.inventario.service.ReintegroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoints del flujo de reintegro de bienes.
 */
@RestController
@RequestMapping("/v1/reintegros")
@Tag(name = "Reintegros", description = "Solicitudes de reintegro de bienes y su trazabilidad")
public class ReintegroController {

    private static final String XLSX_MEDIA_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private static final int TAMANO_PAGINA_MAX = 50;

    private final ReintegroService reintegroService;

    public ReintegroController(ReintegroService reintegroService) {
        this.reintegroService = reintegroService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea una solicitud de reintegro de bienes propios (queda pendiente de ticket)")
    public ReintegroDTO crear(@Valid @RequestBody CrearReintegroRequest request) {
        return reintegroService.crear(CurrentUser.responsableId(), request);
    }

    @GetMapping
    @Operation(summary = "Historial paginado de reintegros de la cuenta autenticada",
            description = "Parámetros: page (base 0), size (máx 50, def 10). Más recientes primero.")
    public PaginaDTO<ReintegroDTO> historial(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        int tamano = Math.min(size, TAMANO_PAGINA_MAX);
        return reintegroService.historialPaginado(CurrentUser.responsableId(), page, tamano);
    }

    @GetMapping("/pendientes-ticket/conteo")
    @Operation(summary = "Cuenta los reintegros pendientes de registrar ticket")
    public Map<String, Long> contarPendientesTicket() {
        return Map.of("pendientes", reintegroService.contarPendientesTicket(CurrentUser.responsableId()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un reintegro propio por id")
    public ReintegroDTO obtener(@PathVariable Long id) {
        return reintegroService.obtener(id, CurrentUser.responsableId());
    }

    @PostMapping("/{id}/ticket")
    @Operation(summary = "Registra el número de ticket y formaliza el reintegro")
    public ReintegroDTO registrarTicket(@PathVariable Long id,
                                        @Valid @RequestBody RegistrarTicketRequest request) {
        return reintegroService.registrarTicket(id, CurrentUser.responsableId(), request.numeroTicket());
    }

    @PostMapping("/{id}/anular")
    @Operation(summary = "Anula un reintegro pendiente y libera sus bienes")
    public ReintegroDTO anular(@PathVariable Long id) {
        return reintegroService.anular(id, CurrentUser.responsableId());
    }

    @GetMapping("/{id}/documento")
    @Operation(summary = "Descarga el documento Excel del reintegro")
    public ResponseEntity<Resource> descargarDocumento(@PathVariable Long id) {
        byte[] contenido = reintegroService.generarDocumento(id, CurrentUser.responsableId());
        String archivo = "Reintegro_%d.xlsx".formatted(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + archivo + "\"")
                .contentType(MediaType.parseMediaType(XLSX_MEDIA_TYPE))
                .body(new ByteArrayResource(contenido));
    }
}
