package com.udea.inventario.excel.model;

import java.time.LocalDate;
import java.util.List;

/**
 * Datos necesarios para generar un documento Excel de solicitud de reintegro.
 */
public record ReintegroExcelData(
        LocalDate fecha,
        String usuario,
        String identificacion,
        String dependencia,
        String centroCosto,
        String telefono,
        String ubicacionFisica,
        List<Item> items
) {
    public ReintegroExcelData {
        items = items == null ? List.of() : List.copyOf(items);
    }

    /** Línea de bien a reintegrar. */
    public record Item(
            String activoFijo,
            String subnumero,
            String numeroInventario,
            String descripcion,
            String marca,
            String serial,
            String ubicacion,
            int cantidad
    ) {
    }
}
