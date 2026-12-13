package com.udea.inventario.excel;

import com.udea.inventario.excel.model.BienExcel;
import com.udea.inventario.excel.model.ControlBienesExcel;
import com.udea.inventario.exception.ExcelProcessingException;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ControlBienesReaderTest {

    private final ControlBienesReader reader = new ControlBienesReader();

    @Test
    void leeEncabezadoYBienesDelArchivoDeVictor() throws Exception {
        try (InputStream in = new ClassPathResource("excel/control-bienes-victor.xlsx").getInputStream()) {
            ControlBienesExcel result = reader.read(in);

            assertThat(result.codigoEmpleado()).isEqualTo("00002381");
            assertThat(result.cedula()).isEqualTo("8164914");
            assertThat(result.nombre()).isEqualTo("SANTAMARIA MEJIA VICTOR DANIEL");
            assertThat(result.dependencia()).contains("DECANATURA");
            assertThat(result.bienes()).hasSize(829);

            BienExcel primero = result.bienes().get(0);
            assertThat(primero.codigoActivo()).isEqualTo("280100008454-0");
            assertThat(primero.numeroInventario()).isEqualTo("101323");
            assertThat(primero.descripcion()).isEqualTo("COLUMNA DE MULTIMEDIOS");
        }
    }

    @Test
    void leeElInventarioDeJuanDiego() throws Exception {
        try (InputStream in = new ClassPathResource("excel/control-bienes-juandiego.xlsx").getInputStream()) {
            ControlBienesExcel result = reader.read(in);

            assertThat(result.cedula()).isEqualTo("98559584");
            assertThat(result.nombre()).isEqualTo("VELEZ SERNA JUAN DIEGO");
            assertThat(result.bienes()).hasSize(1029);
        }
    }

    @Test
    void lanzaExcepcionConArchivoInvalido() {
        byte[] basura = "no soy un excel".getBytes();
        assertThatThrownBy(() -> reader.read(new ByteArrayInputStream(basura)))
                .isInstanceOf(ExcelProcessingException.class);
    }
}
