package com.udea.inventario.excel.model;

/**
 * Genera la clave de negocio canónica de un bien a partir de su código de activo y
 * número de inventario. Centraliza la normalización para que el cruce de inventarios
 * sea estable e independiente de espacios o mayúsculas.
 */
public final class ClaveBien {

    private ClaveBien() {
    }

    public static String of(String codigoActivo, String numeroInventario) {
        String codigo = normalizar(codigoActivo);
        String inventario = normalizar(numeroInventario);
        return codigo + "|" + inventario;
    }

    private static String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase();
    }
}
