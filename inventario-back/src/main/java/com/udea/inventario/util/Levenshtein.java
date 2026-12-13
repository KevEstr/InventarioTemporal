package com.udea.inventario.util;

/**
 * Implementación minimalista de la distancia de edición (Levenshtein).
 *
 * <p>Se utiliza para detectar posibles coincidencias aproximadas entre códigos de
 * activos/números de inventario durante el cruce de traslados. No depende de
 * librerías externas y opera en O(m·n) con O(min(m,n)) espacio.</p>
 */
public final class Levenshtein {

    private Levenshtein() {
    }

    /**
     * Calcula la distancia de edición entre dos cadenas.
     * Devuelve {@link Integer#MAX_VALUE} si cualquiera de las dos es {@code null}.
     */
    public static int distancia(String a, String b) {
        if (a == null || b == null) {
            return Integer.MAX_VALUE;
        }
        // Optimización: asegurar que la fila corta sea la de columnas.
        if (a.length() < b.length()) {
            return distancia(b, a);
        }
        int[] prev = new int[b.length() + 1];
        int[] curr = new int[b.length() + 1];

        for (int j = 0; j <= b.length(); j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            curr[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int costo = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                curr[j] = Math.min(
                        Math.min(curr[j - 1] + 1, prev[j] + 1),
                        prev[j - 1] + costo
                );
            }
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }
        return prev[b.length()];
    }
}
