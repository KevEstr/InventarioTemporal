package com.udea.inventario.domain.enums;

/**
 * Estado de una solicitud de traslado de bienes entre responsables.
 */
public enum EstadoTraslado {

    /** La solicitud fue creada pero aún no se ha enviado al destinatario. */
    BORRADOR,

    /** El documento de traslado fue generado y enviado por correo. */
    ENVIADO,

    /**
     * El traslado se confirmó automáticamente porque el responsable destino
     * reportó los bienes en su inventario actualizado.
     */
    COMPLETADO,

    /** La solicitud fue anulada antes de completarse. */
    ANULADO
}
