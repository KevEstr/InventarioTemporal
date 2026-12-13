package com.udea.inventario.controller;

import com.udea.inventario.dto.CrearReclamacionRequest;
import com.udea.inventario.dto.PaginaDTO;
import com.udea.inventario.dto.ReclamacionDTO;
import com.udea.inventario.dto.TrasladoDTO;
import com.udea.inventario.security.CurrentUser;
import com.udea.inventario.service.ReclamacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
 * Endpoints del flujo de reclamaciones.
 */
@RestController
@RequestMapping("/v1/reclamaciones")
@Tag(name = "Reclamaciones", description = "Avisos de bienes en poder de terceros")
public class ReclamacionController {

    private static final int TAMANO_PAGINA_MAX = 50;

    private final ReclamacionService reclamacionService;

    public ReclamacionController(ReclamacionService reclamacionService) {
        this.reclamacionService = reclamacionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea una reclamación de bienes que figuran a nombre de otro responsable")
    public ReclamacionDTO crear(@Valid @RequestBody CrearReclamacionRequest request) {
        return reclamacionService.crear(CurrentUser.responsableId(), request);
    }

    @GetMapping("/recibidas")
    @Operation(summary = "Lista las reclamaciones recibidas paginadas",
            description = "Parámetros: page (base 0), size (máx 50, def 10). Ordenadas más recientes primero.")
    public PaginaDTO<ReclamacionDTO> recibidas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        int tamano = Math.min(size, TAMANO_PAGINA_MAX);
        return reclamacionService.recibidasPaginado(CurrentUser.responsableId(), page, tamano);
    }

    @GetMapping("/recibidas/pendientes/conteo")
    @Operation(summary = "Cuenta las reclamaciones pendientes de la cuenta autenticada")
    public Map<String, Long> contarPendientes() {
        return Map.of("pendientes", reclamacionService.contarPendientes(CurrentUser.responsableId()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una reclamación por id")
    public ReclamacionDTO obtener(@PathVariable Long id) {
        return reclamacionService.obtener(id);
    }

    @PostMapping("/{id}/generar-traslado")
    @Operation(summary = "Genera la solicitud de traslado a partir de una reclamación pendiente")
    public TrasladoDTO generarTraslado(@PathVariable Long id,
                                       @RequestParam(value = "numero", required = false) String numero) {
        return reclamacionService.generarTraslado(id, CurrentUser.responsableId(), numero);
    }

    @PostMapping("/{id}/rechazar")
    @Operation(summary = "Rechaza una reclamación pendiente")
    public ReclamacionDTO rechazar(@PathVariable Long id) {
        return reclamacionService.rechazar(id, CurrentUser.responsableId());
    }
}
