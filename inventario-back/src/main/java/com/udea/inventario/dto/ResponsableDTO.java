package com.udea.inventario.dto;

/**
 * Representación de un responsable para respuestas de la API.
 */
public record ResponsableDTO(
        Long id,
        String cedula,
        String codigoEmpleado,
        String nombre,
        String correo,
        String facultad,
        String departamento,
        String dependencia,
        String centroCosto,
        String ubicacion
) {
}
