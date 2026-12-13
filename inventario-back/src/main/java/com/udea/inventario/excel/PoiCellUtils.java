package com.udea.inventario.excel;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Utilidades de lectura/escritura de celdas tolerantes a celdas vacías, tipos
 * heterogéneos y números formateados como texto. Apache POI usa índices base 0,
 * mientras que {@link ExcelLayout} usa índices base 1 (como los muestra Excel),
 * por lo que estos helpers hacen la conversión.
 */
public final class PoiCellUtils {

    private PoiCellUtils() {
    }

    /** Lee una celda como texto saneado (índices base 1). Devuelve cadena vacía si no hay valor. */
    public static String getString(Sheet sheet, int row1, int col1) {
        Cell cell = cell(sheet, row1, col1, false);
        return cell == null ? "" : getString(cell);
    }

    /** Convierte el contenido de una celda a texto, normalizando números enteros y fechas. */
    public static String getString(Cell cell) {
        if (cell == null) {
            return "";
        }
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case NUMERIC -> numericToString(cell);
            case FORMULA -> formulaToString(cell);
            default -> "";
        };
    }

    private static String numericToString(Cell cell) {
        if (DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().toLocalDate().toString();
        }
        double d = cell.getNumericCellValue();
        if (d == Math.floor(d) && !Double.isInfinite(d)) {
            return BigDecimal.valueOf((long) d).toPlainString();
        }
        return BigDecimal.valueOf(d).toPlainString();
    }

    private static String formulaToString(Cell cell) {
        try {
            return cell.getStringCellValue().trim();
        } catch (IllegalStateException ex) {
            double d = cell.getNumericCellValue();
            if (d == Math.floor(d)) {
                return String.valueOf((long) d);
            }
            return String.valueOf(d);
        }
    }

    /** Lee una fecha de una celda (base 1) o {@code null} si no es interpretable. */
    public static LocalDate getDate(Sheet sheet, int row1, int col1) {
        Cell cell = cell(sheet, row1, col1, false);
        if (cell == null) {
            return null;
        }
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getDateCellValue().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        String raw = getString(cell);
        try {
            return raw.isBlank() ? null : LocalDate.parse(raw);
        } catch (Exception ex) {
            return null;
        }
    }

    /** Escribe texto en una celda (base 1), creando fila y celda si no existen. */
    public static void setString(Sheet sheet, int row1, int col1, String value) {
        cell(sheet, row1, col1, true).setCellValue(value == null ? "" : value);
    }

    /** Escribe un número en una celda (base 1), creando fila y celda si no existen. */
    public static void setNumber(Sheet sheet, int row1, int col1, double value) {
        cell(sheet, row1, col1, true).setCellValue(value);
    }

    private static Cell cell(Sheet sheet, int row1, int col1, boolean create) {
        int r = row1 - 1;
        int c = col1 - 1;
        Row row = sheet.getRow(r);
        if (row == null) {
            if (!create) {
                return null;
            }
            row = sheet.createRow(r);
        }
        Cell cell = row.getCell(c);
        if (cell == null && create) {
            cell = row.createCell(c);
        }
        return cell;
    }
}
