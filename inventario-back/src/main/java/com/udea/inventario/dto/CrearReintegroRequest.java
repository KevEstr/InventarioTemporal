package com.udea.inventario.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/**
 * Petición para generar una solicitud de reintegro de bienes de la cuenta autenticada.
 *
 * @param fecha             fecha de la solicitud; si es nula se usa la actual
 * @param telefono          teléfono de contacto (opcional)
 * @param ubicacionFisica   ubicación física desde donde se reintegra (opcional)
 * @param numerosInventario números de inventario de los bienes a reintegrar
 */
public record CrearReintegroRequest(
        LocalDate fecha,
        String telefono,
        String ubicacionFisica,

        @NotNull(message = "Debe indicar los bienes a reintegrar")
        @NotEmpty(message = "Debe indicar al menos un bien a reintegrar")
        List<String> numerosInventario
) {
}
