package com.udea.inventario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos de registro de una cuenta nueva.
 *
 * @param correo       correo institucional (será el usuario de inicio de sesión)
 * @param password     contraseña en texto plano (se cifra con BCrypt al persistir)
 * @param nombres      nombres de la persona
 * @param apellidos    apellidos de la persona
 * @param facultad     facultad de la UdeA (se normaliza a su forma canónica)
 * @param departamento departamento o dependencia interna (se normaliza)
 */
public record RegisterRequest(
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        String correo,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres")
        String password,

        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 120, message = "Los nombres no pueden superar 120 caracteres")
        String nombres,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 120, message = "Los apellidos no pueden superar 120 caracteres")
        String apellidos,

        @NotBlank(message = "La facultad es obligatoria")
        @Size(max = 150, message = "La facultad no puede superar 150 caracteres")
        String facultad,

        @NotBlank(message = "El departamento es obligatorio")
        @Size(max = 150, message = "El departamento no puede superar 150 caracteres")
        String departamento
) {
}
