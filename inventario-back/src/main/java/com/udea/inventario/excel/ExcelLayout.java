package com.udea.inventario.excel;

/**
 * Constantes que describen la disposición exacta (filas y columnas, base 1) de los
 * tres formatos Excel manejados por la división de servicios logísticos.
 *
 * <p>Los índices se derivaron del análisis de los archivos reales suministrados:
 * «Control de Bienes», «Solicitud de Traslado» y «Solicitud de Reintegro». Centralizar
 * estos números evita números mágicos dispersos por los lectores y escritores.</p>
 */
public final class ExcelLayout {

    private ExcelLayout() {
    }

    /** Layout del listado de activos fijos por responsable («Control de Bienes»). */
    public static final class ControlBienes {
        private ControlBienes() {
        }

        public static final String SHEET = "report name";

        /** Fila del encabezado «Nombre:» con el dato {@code codigo-cedula-NOMBRE}. */
        public static final int ROW_NOMBRE = 8;
        public static final int COL_NOMBRE_LABEL = 2;   // "Nombre:"
        public static final int COL_NOMBRE_VALOR = 4;   // 00002381-8164914-SANTAMARIA...
        public static final int COL_CCOSTO_LABEL = 11;  // "CCosto:"
        public static final int COL_CCOSTO_VALOR = 13;

        public static final int ROW_DEPENDENCIA = 10;
        public static final int COL_DEPENDENCIA_VALOR = 6;

        /** Fila con los títulos de columna de los bienes. */
        public static final int ROW_TABLE_HEADER = 12;

        /** Primera fila candidata a contener un bien. */
        public static final int ROW_FIRST_DATA = 13;

        // Columnas de cada bien
        public static final int COL_CODIGO_ACTIVO = 2;
        public static final int COL_NUMERO_INVENTARIO = 6;
        public static final int COL_DESCRIPCION = 7;
        public static final int COL_MARCA = 9;
        public static final int COL_SERIAL = 14;
        public static final int COL_UBICACION = 16;
        public static final int COL_CENTRO_COSTO = 19;
    }

    /** Layout de la solicitud de traslado de bienes. */
    public static final class Traslado {
        private Traslado() {
        }

        public static final String SHEET = "Solicitudtraslado";

        public static final int ROW_TITULO = 2;
        public static final int COL_TITULO = 2;

        // Fecha de solicitud
        public static final int ROW_FECHA = 4;
        public static final int COL_DIA = 10;
        public static final int COL_MES = 11;
        public static final int COL_ANIO = 12;

        public static final int ROW_NUMERO = 6;
        public static final int COL_NUMERO_LABEL = 8; // "Traslado Nro. "

        // Bloque origen / destino
        public static final int ROW_HEADER_PARTES = 8;
        public static final int ROW_ORIGEN = 9;
        public static final int ROW_DESTINO = 10;
        public static final int COL_TIPO = 1;          // "Origen" / "Destino"
        public static final int COL_RESPONSABLE = 2;
        public static final int COL_CEDULA = 5;
        public static final int COL_UBICACION = 6;
        public static final int COL_CENTRO_COSTO = 8;
        public static final int COL_DEPENDENCIA = 9;
        public static final int COL_CORREO = 11;

        // Tabla de bienes
        public static final int ROW_TABLE_HEADER = 13;
        public static final int ROW_FIRST_ITEM = 15;
        public static final int COL_ITEM_CODIGO = 1;
        public static final int COL_ITEM_INVENTARIO = 2;
        public static final int COL_ITEM_CANTIDAD = 3;
        public static final int COL_ITEM_DESCRIPCION = 4;
    }

    /** Layout de la solicitud de reintegro de bienes. */
    public static final class Reintegro {
        private Reintegro() {
        }

        public static final String SHEET = "Solicitud Reintegro";

        public static final int ROW_TITULO = 1;
        public static final int COL_TITULO = 2;

        public static final int ROW_FECHA = 6;
        public static final int COL_FECHA_VALOR = 2;

        public static final int ROW_USUARIO = 8;
        public static final int COL_USUARIO_VALOR = 2;
        public static final int COL_IDENT_VALOR = 7;

        public static final int ROW_DEPENDENCIA = 10;
        public static final int COL_DEPENDENCIA_VALOR = 2;
        public static final int COL_CCOSTO_VALOR = 7;

        public static final int ROW_TELEFONO = 12;
        public static final int COL_TELEFONO_VALOR = 2;
        public static final int COL_UBICACION_VALOR = 5;

        public static final int ROW_TABLE_HEADER = 15;
        public static final int ROW_FIRST_ITEM = 16;
        public static final int COL_ACTIVO_FIJO = 1;
        public static final int COL_SUBNUMERO = 2;
        public static final int COL_NUMERO_INVENTARIO = 3;
        public static final int COL_DESCRIPCION = 4;
        public static final int COL_MARCA = 5;
        public static final int COL_SERIAL = 6;
        public static final int COL_UBICACION = 7;
        public static final int COL_CANTIDAD = 8;
    }
}
