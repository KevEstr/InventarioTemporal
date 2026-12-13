package com.udea.inventario.service;

/**
 * Abstracción del envío de notificaciones (correo) con documentos adjuntos.
 * Permite desacoplar la lógica de negocio del proveedor concreto de correo.
 */
public interface NotificacionService {

    /**
     * Envía un documento de traslado al responsable destino.
     *
     * @param destinatario     correo del destinatario
     * @param asunto           asunto del mensaje
     * @param cuerpo           cuerpo del mensaje
     * @param nombreArchivo    nombre del archivo adjunto (.xlsx)
     * @param adjunto          contenido binario del Excel
     */
    void enviarDocumento(String destinatario, String asunto, String cuerpo,
                         String nombreArchivo, byte[] adjunto);
}
