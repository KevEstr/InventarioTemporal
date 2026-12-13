package com.udea.inventario.exception;

/**
 * Excepción base para violaciones de reglas de negocio. Se traduce a HTTP 4xx.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
