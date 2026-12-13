package com.udea.inventario.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/**
 * Petición para crear una solicitud de traslado. El origen es siempre la cuenta
 * autenticada. El destino puede ser un responsable existente (por id) o uno nuevo
 * creado a partir de datos manuales cuando la persona no está registrada.
 *
 * <p>Si {@code responsableDestinoId} es null, se usa {@code destinoManual} para
 * crear un responsable nuevo. Al menos uno de los dos debe estar presente.</p>
 */
public record CrearTrasladoRequest(
        String numero,
        LocalDate fecha,

        /** ID del responsable destino (null si se usa destinoManual). */
        Long responsableDestinoId,

        String correoDestino,

        /** Datos manuales del destino cuando la persona no está registrada. */
        DestinoManual destinoManual,

        @NotNull(message = "Debe indicar los bienes a trasladar")
        @NotEmpty(message = "Debe indicar al menos un bien a trasladar")
        List<String> numerosInventario
) {

    /**
     * Datos de un responsable destino que no está registrado en el sistema.
     */
    public record DestinoManual(
            String nombre,
            String cedula,
            String correo,
            String facultad,
            String departamento,
            String ubicacion,
            String centroCosto
    ) {
    }
}
