package com.udea.inventario.excel.model;

/**
 * Representa una fila de bien leída de un «Control de Bienes», sin lógica de
 * persistencia. Es la unidad mínima de información intercambiada con el Excel.
 *
 * @param codigoActivo      código del activo (p. ej. {@code 280100012702-0})
 * @param numeroInventario  número de inventario (puede ser alfanumérico)
 * @param descripcion       descripción del bien
 * @param marca             marca o anotación
 * @param serial            serial del bien
 * @param ubicacion         ubicación física
 * @param centroCosto       centro de costo asociado
 */
public record BienExcel(
        String codigoActivo,
        String numeroInventario,
        String descripcion,
        String marca,
        String serial,
        String ubicacion,
        String centroCosto
) {
    /** Clave de negocio que identifica de forma única a un bien entre documentos. */
    public String claveNegocio() {
        return ClaveBien.of(codigoActivo, numeroInventario);
    }
}
