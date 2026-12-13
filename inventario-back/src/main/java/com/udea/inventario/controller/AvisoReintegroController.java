package com.udea.inventario.controller;

import com.udea.inventario.dto.AvisoReintegroDTO;
import com.udea.inventario.dto.CrearAvisoReintegroRequest;
import com.udea.inventario.dto.ReintegroDTO;
import com.udea.inventario.security.CurrentUser;
import com.udea.inventario.service.AvisoReintegroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Endpoints del flujo de avisos de reintegro: una persona informa al dueño de bienes
 * que debería generar un reintegro.
 */
@RestController
@RequestMapping("/v1/avisos-reintegro")
@Tag(name = "Avisos de Reintegro", description = "Notificaciones para solicitar reintegros a otros responsables")
public class AvisoReintegroController {

    private final AvisoReintegroService avisoService;

    public AvisoReintegroController(AvisoReintegroService avisoService) {
        this.avisoService = avisoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un aviso de reintegro dirigido al dueño de los bienes")
    public AvisoReintegroDTO crear(@Valid @RequestBody CrearAvisoReintegroRequest request) {
        return avisoService.crear(CurrentUser.responsableId(), request);
    }

    @GetMapping("/recibidos")
    @Operation(summary = "Lista los avisos de reintegro recibidos por la cuenta autenticada")
    public List<AvisoReintegroDTO> recibidos() {
        return avisoService.recibidos(CurrentUser.responsableId());
    }

    @GetMapping("/recibidos/pendientes/conteo")
    @Operation(summary = "Cuenta los avisos de reintegro pendientes de la cuenta")
    public Map<String, Long> contarPendientes() {
        return Map.of("pendientes", avisoService.contarPendientes(CurrentUser.responsableId()));
    }

    @PostMapping("/{id}/generar-reintegro")
    @Operation(summary = "Acepta el aviso y genera el reintegro automáticamente")
    public ReintegroDTO generarReintegro(@PathVariable Long id) {
        return avisoService.generarReintegro(id, CurrentUser.responsableId());
    }

    @PostMapping("/{id}/rechazar")
    @Operation(summary = "Rechaza un aviso de reintegro pendiente")
    public AvisoReintegroDTO rechazar(@PathVariable Long id) {
        return avisoService.rechazar(id, CurrentUser.responsableId());
    }
}
