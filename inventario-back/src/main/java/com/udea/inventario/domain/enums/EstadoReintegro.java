package com.udea.inventario.domain.enums;

/**
 * Estado de una solicitud de reintegro de bienes.
 */
public enum EstadoReintegro {

    /**
     * El reintegro fue generado pero aún no se ha formalizado: falta registrar el número
     * de ticket de soluciones.udea.edu.co.
     */
    PENDIENTE_TICKET,

    /** El reintegro quedó formalizado con su número de ticket. */
    REINTEGRADO,

    /** El reintegro fue anulado antes de formalizarse. */
    ANULADO
}
