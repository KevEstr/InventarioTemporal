package com.udea.inventario.domain.enums;

/**
 * Tipos de documento Excel que el sistema sabe leer y/o generar.
 */
public enum TipoDocumento {

    /** Listado de activos fijos por responsable («Control de Bienes»). */
    CONTROL_BIENES,

    /** Solicitud de traslado de bienes entre responsables. */
    TRASLADO,

    /** Solicitud de reintegro de bienes a servicios logísticos. */
    REINTEGRO
}
