package com.udea.inventario.dto;

import com.udea.inventario.domain.enums.EstadoReintegro;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Representación de una solicitud de reintegro para respuestas de la API.
 */
public record ReintegroDTO(
        Long id,
        LocalDate fechaSolicitud,
        EstadoReintegro estado,
        String numeroTicket,
        String telefono,
        String ubicacionFisica,
        Instant formalizadoAt,
        Instant createdAt,
        List<ItemDTO> items
) {

    public record ItemDTO(
            String codigoActivo,
            String numeroInventario,
            String descripcion,
            String marca,
            String serial,
            String ubicacion
    ) {
    }
}
