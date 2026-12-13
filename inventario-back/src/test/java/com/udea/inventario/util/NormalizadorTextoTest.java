package com.udea.inventario.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NormalizadorTextoTest {

    @Test
    void distintasVariacionesDeFacultadSeMapeanAlNombreCanonico() {
        String esperado = "Facultad de Ingeniería";
        assertThat(NormalizadorTexto.normalizarFacultad("Facultad de Ingenieria")).isEqualTo(esperado);
        assertThat(NormalizadorTexto.normalizarFacultad("FACULTAD DE INGENIERIA")).isEqualTo(esperado);
        assertThat(NormalizadorTexto.normalizarFacultad("facultad de ingeniería")).isEqualTo(esperado);
        assertThat(NormalizadorTexto.normalizarFacultad("  facultad   de  ingenieria ")).isEqualTo(esperado);
    }

    @Test
    void facultadNoCatalogadaSeFormateaComoTitulo() {
        assertThat(NormalizadorTexto.normalizarFacultad("facultad de cosas raras"))
                .isEqualTo("Facultad de Cosas Raras");
    }

    @Test
    void departamentoSeFormateaComoTituloRespetandoConectores() {
        assertThat(NormalizadorTexto.normalizarDependencia("DEPARTAMENTO DE RECURSOS DE APOYO"))
                .isEqualTo("Departamento de Recursos de Apoyo");
        assertThat(NormalizadorTexto.normalizarDependencia("decanatura")).isEqualTo("Decanatura");
    }

    @Test
    void valoresVaciosDevuelvenNull() {
        assertThat(NormalizadorTexto.normalizarFacultad("")).isNull();
        assertThat(NormalizadorTexto.normalizarFacultad(null)).isNull();
        assertThat(NormalizadorTexto.normalizarDependencia("   ")).isNull();
    }
}
