package com.udea.inventario.dto;

import jakarta.validation.constraints.Email;

/**
 * Petición para actualizar los datos de contacto de un responsable, necesarios para
 * poder enviarle documentos por correo.
 *
 * @param correo    correo electrónico del responsable
 * @param ubicacion ubicación física del responsable
 */
public record ActualizarContactoRequest(
        @Email(message = "El correo no tiene un formato válido")
        String correo,
        String ubicacion
) {
}
