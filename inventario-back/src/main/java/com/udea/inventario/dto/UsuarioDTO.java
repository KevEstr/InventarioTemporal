package com.udea.inventario.dto;

/**
 * Datos públicos de una cuenta de usuario (nunca incluye la contraseña).
 */
public record UsuarioDTO(
        Long id,
        String correo,
        String nombres,
        String apellidos,
        Long responsableId
) {
}
