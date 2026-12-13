package com.udea.inventario.excel;

import com.udea.inventario.excel.model.ReintegroExcelData;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.List;

import static com.udea.inventario.excel.ExcelLayout.Reintegro;
import static org.assertj.core.api.Assertions.assertThat;

class ReintegroWriterTest {

    private final ReintegroWriter writer = new ReintegroWriter();

    @Test
    void generaDocumentoConDatosDeUsuarioEItems() throws Exception {
        ReintegroExcelData data = new ReintegroExcelData(
                LocalDate.of(2026, 5, 27),
                "Juan Diego Velez Serna", "98559584",
                "Facultad de Ingenieria", "21310001", "2195526", "19-323",
                List.of(new ReintegroExcelData.Item(
                        "890110045285", "0", "165803", "Impresora Laser",
                        "Kyocera", "LPD6345854", "19-323", 1)));

        byte[] bytes = writer.write(data);

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet sheet = wb.getSheet(Reintegro.SHEET);
            assertThat(sheet).isNotNull();

            assertThat(PoiCellUtils.getString(sheet, Reintegro.ROW_TITULO, Reintegro.COL_TITULO))
                    .isEqualTo("SOLICITUD DE REINTEGRO DE BIENES");
            assertThat(PoiCellUtils.getString(sheet, Reintegro.ROW_USUARIO, Reintegro.COL_USUARIO_VALOR))
                    .isEqualTo("Juan Diego Velez Serna");
            assertThat(PoiCellUtils.getString(sheet, Reintegro.ROW_USUARIO, Reintegro.COL_IDENT_VALOR))
                    .isEqualTo("98559584");

            assertThat(PoiCellUtils.getString(sheet, Reintegro.ROW_FIRST_ITEM, Reintegro.COL_NUMERO_INVENTARIO))
                    .isEqualTo("165803");
            assertThat(PoiCellUtils.getString(sheet, Reintegro.ROW_FIRST_ITEM, Reintegro.COL_DESCRIPCION))
                    .isEqualTo("Impresora Laser");
            assertThat(PoiCellUtils.getString(sheet, Reintegro.ROW_FIRST_ITEM, Reintegro.COL_MARCA))
                    .isEqualTo("Kyocera");
        }
    }
}
