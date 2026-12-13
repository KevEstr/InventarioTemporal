package com.udea.inventario.excel;

import com.udea.inventario.excel.model.ReintegroExcelData;
import com.udea.inventario.exception.ExcelProcessingException;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;

import static com.udea.inventario.excel.ExcelLayout.Reintegro;

/**
 * Genera el documento de «Solicitud de Reintegro de Bienes» a partir de la plantilla
 * oficial ({@code templates/plantilla-reintegro.xlsx}). La tabla de ítems se ajusta
 * dinámicamente según la cantidad real de bienes.
 */
@Component
public class ReintegroWriter {

    private static final String PLANTILLA = "/templates/plantilla-reintegro.xlsx";

    /** Primera fila de ítems en la plantilla (base-1). */
    private static final int PRIMERA_FILA_ITEM = Reintegro.ROW_FIRST_ITEM; // 16

    /** Última fila preformateada de ítems en la plantilla (base-1). */
    private static final int ULTIMA_FILA_ITEM = 30;

    /** Número de columnas de la tabla de ítems (COL_ACTIVO_FIJO a COL_CANTIDAD). */
    private static final int PRIMERA_COL = Reintegro.COL_ACTIVO_FIJO; // 1
    private static final int ULTIMA_COL = Reintegro.COL_CANTIDAD;     // 8

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    public byte[] write(ReintegroExcelData data) {
        try (InputStream plantilla = getClass().getResourceAsStream(PLANTILLA)) {
            if (plantilla == null) {
                throw new ExcelProcessingException("No se encontró la plantilla de reintegro");
            }
            try (Workbook workbook = new XSSFWorkbook(plantilla);
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {

                Sheet sheet = workbook.getSheetAt(0);

                escribirDatosUsuario(sheet, data);
                escribirItems(sheet, data);

                workbook.write(out);
                return out.toByteArray();
            }
        } catch (ExcelProcessingException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ExcelProcessingException("No se pudo generar el documento de reintegro", ex);
        }
    }

    private void escribirDatosUsuario(Sheet sheet, ReintegroExcelData data) {
        if (data.fecha() != null) {
            setTexto(sheet, Reintegro.ROW_FECHA, Reintegro.COL_FECHA_VALOR, data.fecha().format(FECHA));
        }
        setTexto(sheet, Reintegro.ROW_USUARIO, Reintegro.COL_USUARIO_VALOR, safe(data.usuario()));
        setTexto(sheet, Reintegro.ROW_USUARIO, Reintegro.COL_IDENT_VALOR, safe(data.identificacion()));
        setTexto(sheet, Reintegro.ROW_DEPENDENCIA, Reintegro.COL_DEPENDENCIA_VALOR, safe(data.dependencia()));
        setTexto(sheet, Reintegro.ROW_DEPENDENCIA, Reintegro.COL_CCOSTO_VALOR, safe(data.centroCosto()));
        setTexto(sheet, Reintegro.ROW_TELEFONO, Reintegro.COL_TELEFONO_VALOR, safe(data.telefono()));
        setTexto(sheet, Reintegro.ROW_TELEFONO, Reintegro.COL_UBICACION_VALOR, safe(data.ubicacionFisica()));
    }

    private void escribirItems(Sheet sheet, ReintegroExcelData data) {
        int totalItems = data.items().size();
        int filasPlantilla = ULTIMA_FILA_ITEM - PRIMERA_FILA_ITEM + 1; // 15
        int diferencia = totalItems - filasPlantilla;

        // Índices base-0 para POI
        int primeraIdx = PRIMERA_FILA_ITEM - 1;   // 15
        int ultimaIdx = ULTIMA_FILA_ITEM - 1;     // 29
        int postTablaIdx = ULTIMA_FILA_ITEM;       // 30 (primera fila después de la tabla, base-0)

        // Capturar estilos de la fila de referencia ANTES de manipular
        Row filaReferencia = sheet.getRow(primeraIdx);
        CellStyle[] estilosRef = new CellStyle[ULTIMA_COL];
        short alturaRef = -1;
        if (filaReferencia != null) {
            alturaRef = filaReferencia.getHeight();
            for (int c = 0; c < ULTIMA_COL; c++) {
                Cell cell = filaReferencia.getCell(c);
                if (cell != null) {
                    estilosRef[c] = cell.getCellStyle();
                }
            }
        }

        if (diferencia < 0) {
            // Menos ítems que filas de plantilla: eliminar sobrantes y subir lo de abajo
            int filasSobrantes = -diferencia;
            int primeraFilaSobranteIdx = primeraIdx + totalItems;

            // Quitar merges de las filas sobrantes
            eliminarMergesEnRango(sheet, primeraFilaSobranteIdx, ultimaIdx);

            // Eliminar filas sobrantes
            for (int r = ultimaIdx; r >= primeraFilaSobranteIdx; r--) {
                Row row = sheet.getRow(r);
                if (row != null) {
                    sheet.removeRow(row);
                }
            }

            // Subir las filas inferiores (firmas, etc.)
            int ultimaFilaSheet = sheet.getLastRowNum();
            if (postTablaIdx <= ultimaFilaSheet) {
                sheet.shiftRows(postTablaIdx, ultimaFilaSheet, -filasSobrantes);
            }

        } else if (diferencia > 0) {
            // Más ítems que filas de plantilla: bajar lo de abajo y crear filas nuevas
            int ultimaFilaSheet = sheet.getLastRowNum();
            if (postTablaIdx <= ultimaFilaSheet) {
                sheet.shiftRows(postTablaIdx, ultimaFilaSheet, diferencia);
            }

            // Crear filas extras con el estilo de la plantilla
            for (int i = 0; i < diferencia; i++) {
                int filaIdx = ultimaIdx + 1 + i;
                Row nueva = sheet.getRow(filaIdx);
                if (nueva == null) {
                    nueva = sheet.createRow(filaIdx);
                }
                if (alturaRef > 0) {
                    nueva.setHeight(alturaRef);
                }
                for (int c = 0; c < ULTIMA_COL; c++) {
                    Cell cell = nueva.getCell(c);
                    if (cell == null) {
                        cell = nueva.createCell(c);
                    }
                    if (estilosRef[c] != null) {
                        cell.setCellStyle(estilosRef[c]);
                    }
                }
            }
        }

        // Escribir los ítems
        int row = PRIMERA_FILA_ITEM;
        for (ReintegroExcelData.Item item : data.items()) {
            limpiarFila(sheet, row);

            setTexto(sheet, row, Reintegro.COL_ACTIVO_FIJO, safe(item.activoFijo()));
            setTexto(sheet, row, Reintegro.COL_SUBNUMERO, safe(item.subnumero()));
            setTexto(sheet, row, Reintegro.COL_NUMERO_INVENTARIO, safe(item.numeroInventario()));
            setTexto(sheet, row, Reintegro.COL_DESCRIPCION, safe(item.descripcion()));
            setTexto(sheet, row, Reintegro.COL_MARCA, safe(item.marca()));
            setTexto(sheet, row, Reintegro.COL_SERIAL, safe(item.serial()));
            setTexto(sheet, row, Reintegro.COL_UBICACION, safe(item.ubicacion()));
            setValor(sheet, row, Reintegro.COL_CANTIDAD, item.cantidad());
            row++;
        }

        // Borde inferior en la última fila de ítems
        int ultimaFilaItemIdx = primeraIdx + totalItems - 1;
        Row ultimaFila = sheet.getRow(ultimaFilaItemIdx);
        if (ultimaFila != null) {
            Workbook wb = sheet.getWorkbook();
            for (int c = 0; c < ULTIMA_COL; c++) {
                Cell cell = ultimaFila.getCell(c);
                if (cell == null) {
                    cell = ultimaFila.createCell(c);
                }
                CellStyle original = cell.getCellStyle();
                CellStyle conBorde = wb.createCellStyle();
                conBorde.cloneStyleFrom(original);
                conBorde.setBorderBottom(BorderStyle.THIN);
                cell.setCellStyle(conBorde);
            }
        }
    }

    private void eliminarMergesEnRango(Sheet sheet, int startRow, int endRow) {
        for (int i = sheet.getNumMergedRegions() - 1; i >= 0; i--) {
            CellRangeAddress region = sheet.getMergedRegion(i);
            if (region.getFirstRow() >= startRow && region.getFirstRow() <= endRow) {
                sheet.removeMergedRegion(i);
            }
        }
    }

    private void limpiarFila(Sheet sheet, int row1) {
        for (int col = PRIMERA_COL; col <= ULTIMA_COL; col++) {
            limpiarValor(sheet, row1, col);
        }
    }

    // ---- helpers de celda (índices base-1) ----

    private void setTexto(Sheet sheet, int row1, int col1, String value) {
        celda(sheet, row1, col1).setCellValue(value);
    }

    private void setValor(Sheet sheet, int row1, int col1, double value) {
        celda(sheet, row1, col1).setCellValue(value);
    }

    private void limpiarValor(Sheet sheet, int row1, int col1) {
        Row row = sheet.getRow(row1 - 1);
        if (row == null) return;
        Cell cell = row.getCell(col1 - 1);
        if (cell != null) cell.setBlank();
    }

    private Cell celda(Sheet sheet, int row1, int col1) {
        Row row = sheet.getRow(row1 - 1);
        if (row == null) {
            row = sheet.createRow(row1 - 1);
        }
        Cell cell = row.getCell(col1 - 1);
        if (cell == null) {
            cell = row.createCell(col1 - 1);
        }
        return cell;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
