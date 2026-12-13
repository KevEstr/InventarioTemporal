package com.udea.inventario.support;

import com.udea.inventario.excel.ExcelLayout;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.util.List;

/**
 * Construye archivos «Control de Bienes» en memoria con el mismo layout del formato
 * oficial, para usarlos como fixtures en pruebas del flujo de inventario.
 */
public final class ControlBienesTestFactory {

    private ControlBienesTestFactory() {
    }

    public record FilaBien(String codigoActivo, String numeroInventario, String descripcion) {
    }

    /**
     * Genera un Control de Bienes con el encabezado del responsable y la lista de
     * bienes provista, respetando las posiciones de fila/columna del formato real.
     */
    public static byte[] crear(String codigoEmpleado, String cedula, String nombre,
                               String dependencia, String centroCosto, List<FilaBien> bienes) {
        try (XSSFWorkbook wb = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = wb.createSheet(ExcelLayout.ControlBienes.SHEET);

            set(sheet, ExcelLayout.ControlBienes.ROW_NOMBRE,
                    ExcelLayout.ControlBienes.COL_NOMBRE_LABEL, "Nombre:");
            set(sheet, ExcelLayout.ControlBienes.ROW_NOMBRE,
                    ExcelLayout.ControlBienes.COL_NOMBRE_VALOR,
                    "%s-%s-%s".formatted(codigoEmpleado, cedula, nombre));
            set(sheet, ExcelLayout.ControlBienes.ROW_NOMBRE,
                    ExcelLayout.ControlBienes.COL_CCOSTO_VALOR, centroCosto);
            set(sheet, ExcelLayout.ControlBienes.ROW_DEPENDENCIA,
                    ExcelLayout.ControlBienes.COL_DEPENDENCIA_VALOR, dependencia);

            int row = ExcelLayout.ControlBienes.ROW_FIRST_DATA;
            for (FilaBien bien : bienes) {
                set(sheet, row, ExcelLayout.ControlBienes.COL_CODIGO_ACTIVO, bien.codigoActivo());
                set(sheet, row, ExcelLayout.ControlBienes.COL_NUMERO_INVENTARIO, bien.numeroInventario());
                set(sheet, row, ExcelLayout.ControlBienes.COL_DESCRIPCION, bien.descripcion());
                set(sheet, row, ExcelLayout.ControlBienes.COL_CENTRO_COSTO, centroCosto);
                row += 2; // el formato real intercala filas en blanco
            }

            wb.write(out);
            return out.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo crear el Control de Bienes de prueba", ex);
        }
    }

    private static void set(Sheet sheet, int row1, int col1, String value) {
        Row row = sheet.getRow(row1 - 1);
        if (row == null) {
            row = sheet.createRow(row1 - 1);
        }
        row.createCell(col1 - 1).setCellValue(value);
    }
}
