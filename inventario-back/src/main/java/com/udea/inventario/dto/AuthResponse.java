package com.udea.inventario.dto;

/**
 * Respuesta de autenticación: token de acceso y datos básicos del usuario.
 */
public record AuthResponse(
        String token,
        String tipo,
        UsuarioDTO usuario
) {
    public static AuthResponse bearer(String token, UsuarioDTO usuario) {
        return new AuthResponse(token, "Bearer", usuario);
    }
}
