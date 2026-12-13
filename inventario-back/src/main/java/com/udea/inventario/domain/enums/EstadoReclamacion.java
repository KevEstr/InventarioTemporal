package com.udea.inventario.domain.enums;

/**
 * Estado de una reclamación: el aviso que hace una persona indicando que tiene en su
 * poder bienes que figuran a nombre de otro responsable.
 */
public enum EstadoReclamacion {

    /** La reclamación fue creada y espera que el responsable origen la atienda. */
    PENDIENTE,

    /** El responsable origen generó el traslado a partir de esta reclamación. */
    ATENDIDA,

    /** El responsable origen rechazó la reclamación. */
    RECHAZADA
}
