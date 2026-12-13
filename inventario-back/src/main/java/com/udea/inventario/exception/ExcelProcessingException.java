package com.udea.inventario.exception;

/**
 * Se lanza cuando un archivo Excel no puede leerse o no cumple el formato esperado.
 */
public class ExcelProcessingException extends BusinessException {

    public ExcelProcessingException(String message) {
        super(message);
    }

    public ExcelProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
