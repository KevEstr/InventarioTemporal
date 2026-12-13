package com.udea.inventario.dto;

import com.udea.inventario.domain.enums.EstadoReclamacion;

import java.time.Instant;
import java.util.List;

/**
 * Representación de una reclamación para respuestas de la API.
 */
public record ReclamacionDTO(
        Long id,
        String origenNombre,
        String origenCedula,
        String reclamanteNombre,
        String reclamanteCedula,
        String reclamanteCorreo,
        String reclamanteUbicacion,
        String observaciones,
        EstadoReclamacion estado,
        Long trasladoId,
        Instant createdAt,
        Instant atendidaAt,
        List<ItemDTO> items
) {

    public record ItemDTO(
            String codigoActivo,
            String numeroInventario,
            String descripcion
    ) {
    }
}
