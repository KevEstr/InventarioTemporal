package com.udea.inventario.controller;

import com.udea.inventario.dto.CrearTrasladoRequest;
import com.udea.inventario.dto.PaginaDTO;
import com.udea.inventario.dto.TrasladoDTO;
import com.udea.inventario.security.CurrentUser;
import com.udea.inventario.service.TrasladoService;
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

import java.util.List;

/**
 * Endpoints para crear, consultar, descargar y enviar solicitudes de traslado.
 */
@RestController
@RequestMapping("/v1/traslados")
@Tag(name = "Traslados", description = "Gestión de solicitudes de traslado de bienes")
public class TrasladoController {

    private static final String XLSX_MEDIA_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private static final int TAMANO_PAGINA_DEFAULT = 10;
    private static final int TAMANO_PAGINA_MAX = 50;

    private final TrasladoService trasladoService;

    public TrasladoController(TrasladoService trasladoService) {
        this.trasladoService = trasladoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea una solicitud de traslado de bienes propios hacia otro responsable")
    public TrasladoDTO crear(@Valid @RequestBody CrearTrasladoRequest request) {
        return trasladoService.crear(CurrentUser.responsableId(), request);
    }

    @GetMapping
    @Operation(summary = "Lista los traslados paginados en los que participa la cuenta autenticada",
            description = "Parámetros: page (base 0), size (máx 50, def 10), rol (ORIGEN | DESTINO), historial (true = completados/anulados, false = pendientes).")
    public PaginaDTO<TrasladoDTO> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String rol,
            @RequestParam(defaultValue = "false") boolean historial) {
        int tamano = Math.min(size, TAMANO_PAGINA_MAX);
        return trasladoService.listarDeResponsablePaginado(
                CurrentUser.responsableId(), page, tamano, rol, historial);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una solicitud de traslado por id")
    public TrasladoDTO obtener(@PathVariable Long id) {
        return trasladoService.obtener(id, CurrentUser.responsableId());
    }

    @GetMapping("/{id}/documento")
    @Operation(summary = "Descarga el documento Excel de la solicitud de traslado")
    public ResponseEntity<Resource> descargarDocumento(@PathVariable Long id) {
        byte[] contenido = trasladoService.generarDocumento(id, CurrentUser.responsableId());
        String archivo = "Traslado_%d.xlsx".formatted(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + archivo + "\"")
                .contentType(MediaType.parseMediaType(XLSX_MEDIA_TYPE))
                .body(new ByteArrayResource(contenido));
    }

    @PostMapping("/{id}/enviar")
    @Operation(summary = "Genera y envía por correo el documento de traslado al responsable destino")
    public TrasladoDTO enviar(@PathVariable Long id) {
        return trasladoService.enviar(id, CurrentUser.responsableId());
    }
}
