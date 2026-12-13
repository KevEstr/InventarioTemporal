package com.udea.inventario.excel;

import com.udea.inventario.excel.model.BienExcel;
import com.udea.inventario.excel.model.ControlBienesExcel;
import com.udea.inventario.exception.ExcelProcessingException;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Lee un archivo «Control de Bienes» (listado de activos fijos por responsable) y lo
 * convierte en un {@link ControlBienesExcel}.
 *
 * <p>El encabezado «Nombre:» contiene el patrón {@code codigoEmpleado-cedula-NOMBRE}.
 * Las filas de bienes no son contiguas (Excel intercala filas en blanco), por lo que
 * se identifican por el patrón del código de activo en lugar de asumir contigüidad.</p>
 */
@Component
public class ControlBienesReader {

    private static final Logger log = LoggerFactory.getLogger(ControlBienesReader.class);

    /** Código de activo: dígitos, guion, dígitos. Ej.: {@code 280100012702-0}. */
    private static final Pattern CODIGO_ACTIVO = Pattern.compile("^\\d{6,}-\\d+$");

    public ControlBienesExcel read(InputStream input) {
        try (Workbook workbook = abrir(input)) {
            Sheet sheet = resolveSheet(workbook);
            String[] cabecera = parseNombre(sheet);
            List<BienExcel> bienes = parseBienes(sheet);

            log.debug("Control de Bienes leído: responsable='{}' cedula='{}' bienes={}",
                    cabecera[2], cabecera[1], bienes.size());

            return new ControlBienesExcel(
                    cabecera[0],
                    cabecera[1],
                    cabecera[2],
                    PoiCellUtils.getString(sheet,
                            ExcelLayout.ControlBienes.ROW_DEPENDENCIA,
                            ExcelLayout.ControlBienes.COL_DEPENDENCIA_VALOR),
                    PoiCellUtils.getString(sheet,
                            ExcelLayout.ControlBienes.ROW_NOMBRE,
                            ExcelLayout.ControlBienes.COL_CCOSTO_VALOR),
                    bienes);
        } catch (IOException ex) {
            throw new ExcelProcessingException("No se pudo leer el archivo de Control de Bienes", ex);
        }
    }

    /** Abre el libro traduciendo cualquier error de formato de POI a una excepción de negocio. */
    private Workbook abrir(InputStream input) {
        try {
            return new XSSFWorkbook(input);
        } catch (Exception ex) {
            throw new ExcelProcessingException(
                    "El archivo no es un Excel (.xlsx) válido o está dañado", ex);
        }
    }

    private Sheet resolveSheet(Workbook workbook) {
        Sheet sheet = workbook.getSheet(ExcelLayout.ControlBienes.SHEET);
        if (sheet == null) {
            sheet = workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : null;
        }
        if (sheet == null) {
            throw new ExcelProcessingException("El archivo no contiene hojas de cálculo");
        }
        return sheet;
    }

    /**
     * Extrae {@code [codigoEmpleado, cedula, nombre]} del encabezado «Nombre:».
     * El valor tiene forma {@code 00002381-8164914-SANTAMARIA MEJIA VICTOR DANIEL}.
     */
    private String[] parseNombre(Sheet sheet) {
        String raw = PoiCellUtils.getString(sheet,
                ExcelLayout.ControlBienes.ROW_NOMBRE,
                ExcelLayout.ControlBienes.COL_NOMBRE_VALOR);
        if (raw.isBlank()) {
            throw new ExcelProcessingException(
                    "No se encontró el dato 'Nombre:' del responsable en el encabezado");
        }
        String[] partes = raw.split("-", 3);
        if (partes.length < 3) {
            // Formato inesperado: se conserva todo como nombre para no perder información.
            return new String[]{"", "", raw.trim()};
        }
        return new String[]{partes[0].trim(), partes[1].trim(), partes[2].trim()};
    }

    private List<BienExcel> parseBienes(Sheet sheet) {
        List<BienExcel> bienes = new ArrayList<>();
        int firstRow = ExcelLayout.ControlBienes.ROW_FIRST_DATA;
        int lastRow = sheet.getLastRowNum() + 1; // base 1 inclusive

        for (int row = firstRow; row <= lastRow; row++) {
            String codigo = PoiCellUtils.getString(sheet, row, ExcelLayout.ControlBienes.COL_CODIGO_ACTIVO);
            if (!CODIGO_ACTIVO.matcher(codigo).matches()) {
                continue;
            }
            bienes.add(new BienExcel(
                    codigo,
                    PoiCellUtils.getString(sheet, row, ExcelLayout.ControlBienes.COL_NUMERO_INVENTARIO),
                    PoiCellUtils.getString(sheet, row, ExcelLayout.ControlBienes.COL_DESCRIPCION),
                    PoiCellUtils.getString(sheet, row, ExcelLayout.ControlBienes.COL_MARCA),
                    PoiCellUtils.getString(sheet, row, ExcelLayout.ControlBienes.COL_SERIAL),
                    PoiCellUtils.getString(sheet, row, ExcelLayout.ControlBienes.COL_UBICACION),
                    PoiCellUtils.getString(sheet, row, ExcelLayout.ControlBienes.COL_CENTRO_COSTO)));
        }

        if (bienes.isEmpty()) {
            throw new ExcelProcessingException(
                    "El Control de Bienes no contiene bienes reconocibles (verifique el formato)");
        }
        return bienes;
    }
}
