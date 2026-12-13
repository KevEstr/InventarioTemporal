package com.udea.inventario.dto;

import com.udea.inventario.domain.enums.EstadoTraslado;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Representación de una solicitud de traslado para respuestas de la API.
 */
public record TrasladoDTO(
        Long id,
        String numero,
        LocalDate fechaSolicitud,
        EstadoTraslado estado,
        String origenNombre,
        String origenCedula,
        String destinoNombre,
        String destinoCedula,
        Instant enviadoAt,
        Instant completadoAt,
        String rol,
        List<ItemDTO> items
) {

    public record ItemDTO(
            String codigoActivo,
            String numeroInventario,
            String descripcion,
            int cantidad
    ) {
    }
}
