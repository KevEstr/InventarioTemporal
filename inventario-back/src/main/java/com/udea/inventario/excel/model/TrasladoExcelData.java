package com.udea.inventario.excel.model;

import java.time.LocalDate;
import java.util.List;

/**
 * Datos necesarios para generar un documento Excel de solicitud de traslado.
 */
public record TrasladoExcelData(
        String numero,
        LocalDate fecha,
        Parte origen,
        Parte destino,
        List<Item> items
) {
    public TrasladoExcelData {
        items = items == null ? List.of() : List.copyOf(items);
    }

    /** Datos de una de las partes (origen o destino) del traslado. */
    public record Parte(
            String nombre,
            String cedula,
            String ubicacion,
            String centroCosto,
            String dependencia,
            String correo
    ) {
    }

    /** Línea de bien a trasladar. */
    public record Item(
            String codigoActivo,
            String numeroInventario,
            int cantidad,
            String descripcion
    ) {
    }
}
