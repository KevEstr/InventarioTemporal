package com.udea.inventario.excel;

import com.udea.inventario.excel.model.TrasladoExcelData;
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

import static com.udea.inventario.excel.ExcelLayout.Traslado;

/**
 * Genera el documento de «Solicitud de Traslado de Bienes» a partir de la plantilla
 * oficial ({@code templates/plantilla-traslado.xlsx}). La tabla de ítems se ajusta
 * dinámicamente: se eliminan filas sobrantes o se crean nuevas según la cantidad real
 * de bienes, de modo que el documento siempre muestra exactamente los ítems necesarios.
 */
@Component
public class TrasladoWriter {

    private static final String PLANTILLA = "/templates/plantilla-traslado.xlsx";

    /** Primera fila de ítems en la plantilla (base-1). */
    private static final int PRIMERA_FILA_ITEM = Traslado.ROW_FIRST_ITEM; // 15

    /**
     * Última fila preformateada de ítems en la plantilla (base-1).
     */
    private static final int ULTIMA_FILA_ITEM = 60;

    public byte[] write(TrasladoExcelData data) {
        try (InputStream plantilla = getClass().getResourceAsStream(PLANTILLA)) {
            if (plantilla == null) {
                throw new ExcelProcessingException("No se encontró la plantilla de traslado");
            }
            try (Workbook workbook = new XSSFWorkbook(plantilla);
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {

                Sheet sheet = workbook.getSheetAt(0);

                escribirEncabezado(sheet, data);
                escribirPartes(sheet, data);
                escribirItems(sheet, data);

                workbook.write(out);
                return out.toByteArray();
            }
        } catch (ExcelProcessingException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ExcelProcessingException("No se pudo generar el documento de traslado", ex);
        }
    }

    private void escribirEncabezado(Sheet sheet, TrasladoExcelData data) {
        if (data.fecha() != null) {
            setValor(sheet, Traslado.ROW_FECHA, Traslado.COL_DIA, data.fecha().getDayOfMonth());
            setValor(sheet, Traslado.ROW_FECHA, Traslado.COL_MES, data.fecha().getMonthValue());
            setValor(sheet, Traslado.ROW_FECHA, Traslado.COL_ANIO, data.fecha().getYear());
        }
        String numero = data.numero() == null ? "" : data.numero();
        setTexto(sheet, Traslado.ROW_NUMERO, Traslado.COL_NUMERO_LABEL, "Traslado Nro. " + numero);
    }

    private void escribirPartes(Sheet sheet, TrasladoExcelData data) {
        escribirParte(sheet, Traslado.ROW_ORIGEN, data.origen());
        escribirParte(sheet, Traslado.ROW_DESTINO, data.destino());
    }

    private void escribirParte(Sheet sheet, int row, TrasladoExcelData.Parte parte) {
        setTexto(sheet, row, Traslado.COL_RESPONSABLE, safe(parte.nombre()));
        setTexto(sheet, row, Traslado.COL_CEDULA, safe(parte.cedula()));
        setTexto(sheet, row, Traslado.COL_UBICACION, safe(parte.ubicacion()));
        setTexto(sheet, row, Traslado.COL_CENTRO_COSTO, safe(parte.centroCosto()));
        setTexto(sheet, row, Traslado.COL_DEPENDENCIA, safe(parte.dependencia()));
        setTexto(sheet, row, Traslado.COL_CORREO, safe(parte.correo()));
    }

    private void escribirItems(Sheet sheet, TrasladoExcelData data) {
        int totalItems = data.items().size();
        int filasPlantilla = ULTIMA_FILA_ITEM - PRIMERA_FILA_ITEM + 1; // 46
        int diferencia = totalItems - filasPlantilla;

        // Base-0 indices
        int primeraIdx = PRIMERA_FILA_ITEM - 1;       // 14
        int ultimaIdx = ULTIMA_FILA_ITEM - 1;         // 59
        int postTablaIdx = ULTIMA_FILA_ITEM;           // 60 (primera fila después de la tabla, base-0)

        // Capturar estilos de CADA CELDA de la fila 15 (primera fila de ítems) ANTES de tocar nada.
        // Así las filas extras tendrán exactamente el mismo formato: misma fuente, bordes, alto, etc.
        Row filaReferencia = sheet.getRow(primeraIdx);
        CellStyle[] estilosRef = new CellStyle[12];
        short alturaRef = -1;
        if (filaReferencia != null) {
            alturaRef = filaReferencia.getHeight();
            for (int c = 0; c < 12; c++) {
                Cell cell = filaReferencia.getCell(c);
                if (cell != null) {
                    estilosRef[c] = cell.getCellStyle();
                }
            }
        }

        if (diferencia < 0) {
            // Menos ítems: eliminar filas sobrantes y subir firmas
            int filasSobrantes = -diferencia;
            int primeraFilaSobranteIdx = primeraIdx + totalItems;

            eliminarMergesEnRango(sheet, primeraFilaSobranteIdx, ultimaIdx);

            for (int r = ultimaIdx; r >= primeraFilaSobranteIdx; r--) {
                Row row = sheet.getRow(r);
                if (row != null) {
                    sheet.removeRow(row);
                }
            }

            int ultimaFilaSheet = sheet.getLastRowNum();
            if (postTablaIdx <= ultimaFilaSheet) {
                sheet.shiftRows(postTablaIdx, ultimaFilaSheet, -filasSobrantes);
            }

        } else if (diferencia > 0) {
            // Más ítems: bajar firmas y crear filas con el mismo estilo de la plantilla
            int ultimaFilaSheet = sheet.getLastRowNum();
            if (postTablaIdx <= ultimaFilaSheet) {
                sheet.shiftRows(postTablaIdx, ultimaFilaSheet, diferencia);
            }

            // Crear filas extras (base-0: 60, 61, ... 60+diferencia-1)
            for (int i = 0; i < diferencia; i++) {
                int filaIdx = ultimaIdx + 1 + i;
                Row nueva = sheet.getRow(filaIdx);
                if (nueva == null) {
                    nueva = sheet.createRow(filaIdx);
                }
                if (alturaRef > 0) {
                    nueva.setHeight(alturaRef);
                }
                for (int c = 0; c < 12; c++) {
                    Cell cell = nueva.getCell(c);
                    if (cell == null) {
                        cell = nueva.createCell(c);
                    }
                    if (estilosRef[c] != null) {
                        cell.setCellStyle(estilosRef[c]);
                    }
                }
                // Merge descripción D:L (base-0: col 3 a col 11)
                int mergeFirst = Traslado.COL_ITEM_DESCRIPCION - 1;
                int mergeLast = 11;
                CellRangeAddress merge = new CellRangeAddress(filaIdx, filaIdx, mergeFirst, mergeLast);
                if (!estaCombinada(sheet, merge)) {
                    sheet.addMergedRegion(merge);
                }
            }
        }

        // Escribir los ítems
        int row = PRIMERA_FILA_ITEM;
        for (TrasladoExcelData.Item item : data.items()) {
            limpiarValor(sheet, row, Traslado.COL_ITEM_CODIGO);
            limpiarValor(sheet, row, Traslado.COL_ITEM_INVENTARIO);
            limpiarValor(sheet, row, Traslado.COL_ITEM_CANTIDAD);
            limpiarValor(sheet, row, Traslado.COL_ITEM_DESCRIPCION);

            setTexto(sheet, row, Traslado.COL_ITEM_CODIGO, safe(item.codigoActivo()));
            setTexto(sheet, row, Traslado.COL_ITEM_INVENTARIO, safe(item.numeroInventario()));
            setValor(sheet, row, Traslado.COL_ITEM_CANTIDAD, item.cantidad());
            setTexto(sheet, row, Traslado.COL_ITEM_DESCRIPCION, safe(item.descripcion()));
            row++;
        }

        // Asegurar que la última fila de ítems tenga borde inferior en todas las celdas
        int ultimaFilaItemIdx = primeraIdx + totalItems - 1; // base-0
        Row ultimaFila = sheet.getRow(ultimaFilaItemIdx);
        if (ultimaFila != null) {
            Workbook wb = sheet.getWorkbook();
            for (int c = 0; c < 12; c++) {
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

    private boolean estaCombinada(Sheet sheet, CellRangeAddress objetivo) {
        for (CellRangeAddress region : sheet.getMergedRegions()) {
            if (region.getFirstRow() == objetivo.getFirstRow()
                    && region.getFirstColumn() == objetivo.getFirstColumn()) {
                return true;
            }
        }
        return false;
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
