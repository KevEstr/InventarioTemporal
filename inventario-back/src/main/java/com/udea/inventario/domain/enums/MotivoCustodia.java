package com.udea.inventario.domain.enums;

/**
 * Motivo por el que cambió la custodia de un bien.
 *
 * <ul>
 *   <li>{@link #CARGA_INICIAL} – primera vez que el bien aparece en el sistema.</li>
 *   <li>{@link #TRASLADO} – traslado entre responsables completado (cruce exacto o manual).</li>
 *   <li>{@link #REINTEGRO} – bien devuelto a la División de Servicios Logísticos.</li>
 * </ul>
 */
public enum MotivoCustodia {
    CARGA_INICIAL,
    TRASLADO,
    REINTEGRO
}
