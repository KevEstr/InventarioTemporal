package com.udea.inventario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Petición para formalizar un reintegro registrando el número de ticket generado en
 * soluciones.udea.edu.co.
 */
public record RegistrarTicketRequest(
        @NotBlank(message = "El número de ticket es obligatorio")
        @Size(max = 60, message = "El número de ticket no puede superar 60 caracteres")
        String numeroTicket
) {
}
