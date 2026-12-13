package com.udea.inventario.excel;

import com.udea.inventario.excel.model.TrasladoExcelData;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.List;

import static com.udea.inventario.excel.ExcelLayout.Traslado;
import static org.assertj.core.api.Assertions.assertThat;

class TrasladoWriterTest {

    private final TrasladoWriter writer = new TrasladoWriter();

    @Test
    void generaDocumentoConEncabezadosPartesEItems() throws Exception {
        TrasladoExcelData data = new TrasladoExcelData(
                "TR-001",
                LocalDate.of(2026, 4, 17),
                new TrasladoExcelData.Parte("JUAN DIEGO VELEZ SERNA", "98559584", "21-100",
                        "21310001", "Facultad de Ingeniería", "diego.velez@udea.edu.co"),
                new TrasladoExcelData.Parte("RUBEN ECHAVARRIA", "71738446", "21-129",
                        "21310001", "DRAI - Facultad de Ingeniería", "ruben.echavarria@udea.edu.co"),
                List.of(
                        new TrasladoExcelData.Item("280100012702-0", "118585", 1, "MONITOR DIGITAL"),
                        new TrasladoExcelData.Item("280100012703-0", "118586", 1, "MICROFONO")));

        byte[] bytes = writer.write(data);

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet sheet = wb.getSheet(Traslado.SHEET);
            assertThat(sheet).isNotNull();

            // El título proviene de la plantilla oficial.
            assertThat(PoiCellUtils.getString(sheet, Traslado.ROW_TITULO, Traslado.COL_TITULO))
                    .isEqualTo("SOLICITUD DE TRASLADO DE BIENES");

            // Partes (origen en ROW_ORIGEN, destino en ROW_DESTINO de la plantilla).
            assertThat(PoiCellUtils.getString(sheet, Traslado.ROW_ORIGEN, Traslado.COL_RESPONSABLE))
                    .isEqualTo("JUAN DIEGO VELEZ SERNA");
            assertThat(PoiCellUtils.getString(sheet, Traslado.ROW_DESTINO, Traslado.COL_RESPONSABLE))
                    .isEqualTo("RUBEN ECHAVARRIA");

            // Número de traslado en el rótulo de la plantilla.
            assertThat(PoiCellUtils.getString(sheet, Traslado.ROW_NUMERO, Traslado.COL_NUMERO_LABEL))
                    .contains("TR-001");

            // Primer ítem en la primera fila de datos de la plantilla.
            assertThat(PoiCellUtils.getString(sheet, Traslado.ROW_FIRST_ITEM, Traslado.COL_ITEM_CODIGO))
                    .isEqualTo("280100012702-0");
            assertThat(PoiCellUtils.getString(sheet, Traslado.ROW_FIRST_ITEM, Traslado.COL_ITEM_DESCRIPCION))
                    .isEqualTo("MONITOR DIGITAL");
            // Segundo ítem
            assertThat(PoiCellUtils.getString(sheet, Traslado.ROW_FIRST_ITEM + 1, Traslado.COL_ITEM_INVENTARIO))
                    .isEqualTo("118586");
        }
    }
}
