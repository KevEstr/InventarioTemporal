package com.udea.inventario.exception;

import java.time.Instant;
import java.util.List;

/**
 * Cuerpo estándar de respuesta de error de la API.
 *
 * @param timestamp instante en que ocurrió el error
 * @param status    código HTTP
 * @param error     descripción corta del estado HTTP
 * @param message   mensaje legible para el cliente
 * @param path      ruta de la petición
 * @param details   detalles adicionales (p. ej. errores de validación por campo)
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<String> details
) {
    public static ApiError of(int status, String error, String message, String path, List<String> details) {
        return new ApiError(Instant.now(), status, error, message, path,
                details == null ? List.of() : details);
    }
}
