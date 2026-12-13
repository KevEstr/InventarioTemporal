package com.udea.inventario.controller;

import com.udea.inventario.dto.ActualizarContactoRequest;
import com.udea.inventario.dto.ResponsableDTO;
import com.udea.inventario.mapper.DomainMapper;
import com.udea.inventario.security.CurrentUser;
import com.udea.inventario.service.ResponsableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints de consulta de responsables (para ver inventarios de otros) y de
 * actualización de los datos de contacto de la cuenta autenticada.
 */
@RestController
@RequestMapping("/v1/responsables")
@Tag(name = "Responsables", description = "Consulta de responsables y datos de contacto")
public class ResponsableController {

    private final ResponsableService responsableService;

    public ResponsableController(ResponsableService responsableService) {
        this.responsableService = responsableService;
    }

    @GetMapping
    @Operation(summary = "Lista todos los responsables registrados (para consultar su inventario)")
    public List<ResponsableDTO> listar() {
        return responsableService.listar().stream().map(DomainMapper::toDto).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un responsable por su identificador")
    public ResponsableDTO obtener(@PathVariable Long id) {
        return DomainMapper.toDto(responsableService.obtenerPorId(id));
    }

    @PutMapping("/me/contacto")
    @Operation(summary = "Actualiza el correo y la ubicación de la cuenta autenticada")
    public ResponsableDTO actualizarMiContacto(@Valid @RequestBody ActualizarContactoRequest request) {
        return DomainMapper.toDto(responsableService.actualizarContacto(
                CurrentUser.responsableId(), request.correo(), request.ubicacion()));
    }
}
