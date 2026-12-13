package com.udea.inventario.dto;

import com.udea.inventario.domain.entity.AvisoReintegro;

import java.time.Instant;
import java.util.List;

/**
 * Representación de un aviso de reintegro para respuestas de la API.
 */
public record AvisoReintegroDTO(
        Long id,
        String destinoNombre,
        String destinoCedula,
        String reportanteNombre,
        String observaciones,
        AvisoReintegro.Estado estado,
        Long reintegroId,
        Instant createdAt,
        Instant atendidoAt,
        List<ItemDTO> items
) {

    public record ItemDTO(
            String codigoActivo,
            String numeroInventario,
            String descripcion
    ) {
    }
}
