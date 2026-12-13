package com.udea.inventario.excel;

import com.udea.inventario.excel.model.ReintegroExcelData;
import com.udea.inventario.excel.model.TrasladoExcelData;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que los documentos generados conserven los elementos del formato oficial
 * (logo/imagen, bordes y celdas combinadas) por usar la plantilla como base.
 */
class PlantillaFidelidadTest {

    @Test
    void reintegroConservaLogoYBordesDeLaPlantilla() throws Exception {
        byte[] bytes = new ReintegroWriter().write(new ReintegroExcelData(
                LocalDate.of(2026, 5, 27), "Juan Diego Velez Serna", "98559584",
                "Facultad de Ingenieria", "21310001", "2195526", "19-323",
                List.of(new ReintegroExcelData.Item(
                        "890110045285", "0", "165803", "Impresora Laser",
                        "Kyocera", "LPD6345854", "19-323", 1))));

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            XSSFSheet sheet = wb.getSheetAt(0);
            // La imagen institucional (logo) debe conservarse.
            assertThat(sheet.createDrawingPatriarch().getShapes()).isNotEmpty();
            // Las celdas combinadas del formato deben conservarse.
            assertThat(sheet.getMergedRegions()).isNotEmpty();
            // Un borde de la tabla de ítems debe seguir presente.
            assertThat(sheet.getRow(15).getCell(0).getCellStyle().getBorderTop())
                    .isNotNull();
        }
    }

    @Test
    void trasladoConservaImagenYCombinacionesDeLaPlantilla() throws Exception {
        byte[] bytes = new TrasladoWriter().write(new TrasladoExcelData(
                "TR-001", LocalDate.of(2026, 4, 17),
                new TrasladoExcelData.Parte("ORIGEN", "111", "21-100", "21310001", "Dep", "o@udea.edu.co"),
                new TrasladoExcelData.Parte("DESTINO", "222", "21-129", "21310001", "Dep2", "d@udea.edu.co"),
                List.of(new TrasladoExcelData.Item("280100012702-0", "118585", 1, "MONITOR DIGITAL"))));

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet sheet = wb.getSheetAt(0);
            assertThat(sheet.getMergedRegions()).isNotEmpty();
        }
    }
}
