package com.udea.inventario.excel.model;

import java.util.List;

/**
 * Resultado de leer un archivo «Control de Bienes»: los datos del responsable
 * (extraídos del encabezado) y la lista de bienes a su cargo.
 *
 * @param codigoEmpleado código de empleado del encabezado «Nombre:»
 * @param cedula         cédula del responsable
 * @param nombre         nombre del responsable
 * @param dependencia    dependencia a la que pertenece
 * @param centroCosto    centro de costo del encabezado
 * @param bienes         bienes leídos del listado
 */
public record ControlBienesExcel(
        String codigoEmpleado,
        String cedula,
        String nombre,
        String dependencia,
        String centroCosto,
        List<BienExcel> bienes
) {
    public ControlBienesExcel {
        bienes = bienes == null ? List.of() : List.copyOf(bienes);
    }
}
