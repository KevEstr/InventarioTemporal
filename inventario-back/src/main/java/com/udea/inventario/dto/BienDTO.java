package com.udea.inventario.dto;

import com.udea.inventario.domain.enums.EstadoBien;

/**
 * Representación de un bien para respuestas de la API.
 */
public record BienDTO(
        Long id,
        String codigoActivo,
        String numeroInventario,
        String descripcion,
        String marca,
        String serial,
        String ubicacion,
        String centroCosto,
        EstadoBien estado,
        Long responsableActualId,
        String responsableActualNombre,
        String tenedorNombre,
        String tenedorUbicacion,
        boolean notificadoPorMi
) {
}
