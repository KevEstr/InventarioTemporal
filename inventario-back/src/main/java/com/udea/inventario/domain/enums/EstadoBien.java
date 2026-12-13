package com.udea.inventario.domain.enums;

/**
 * Estado de un bien dentro del ciclo de vida del inventario.
 */
public enum EstadoBien {

    /** El bien está activo y a cargo de su responsable actual. */
    ACTIVO,

    /** El bien fue incluido en una solicitud de traslado aún no completada. */
    EN_TRASLADO,

    /** El bien fue trasladado y su responsabilidad pasó a un nuevo responsable. */
    TRASLADADO,

    /** El bien fue incluido en una solicitud de reintegro aún no formalizada. */
    EN_REINTEGRO,

    /** El bien fue reintegrado a la división de servicios logísticos. */
    REINTEGRADO,

    /** El bien fue dado de baja. */
    DADO_DE_BAJA
}
