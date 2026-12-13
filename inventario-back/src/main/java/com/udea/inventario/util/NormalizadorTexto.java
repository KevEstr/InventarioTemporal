package com.udea.inventario.util;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Normaliza textos institucionales (facultades y dependencias) a una forma canónica,
 * de modo que distintas variaciones de mayúsculas, minúsculas, espacios y tildes se
 * mapeen siempre al mismo valor.
 *
 * <p>Para las facultades existe un catálogo oficial: cualquier variante escrita por el
 * usuario (p. ej. {@code FACULTAD DE INGENIERIA}, {@code facultad de ingenieria}) se
 * resuelve al nombre canónico {@code Facultad de Ingeniería}. Para textos no catalogados
 * se aplica una capitalización tipo título respetando los conectores en español.</p>
 */
public final class NormalizadorTexto {

    private NormalizadorTexto() {
    }

    /** Conectores que permanecen en minúscula salvo al inicio del texto. */
    private static final java.util.Set<String> CONECTORES = java.util.Set.of(
            "de", "del", "la", "las", "los", "el", "y", "e", "en", "a", "o", "u", "con", "para");

    /** Catálogo de facultades de la Universidad de Antioquia (clave normalizada → canónico). */
    private static final Map<String, String> FACULTADES = Arrays.stream(new String[]{
            "Facultad de Ingeniería",
            "Facultad de Ciencias Exactas y Naturales",
            "Facultad de Medicina",
            "Facultad de Ciencias Económicas",
            "Facultad de Ciencias Sociales y Humanas",
            "Facultad de Derecho y Ciencias Políticas",
            "Facultad de Educación",
            "Facultad de Artes",
            "Facultad de Comunicaciones y Filología",
            "Facultad de Enfermería",
            "Facultad de Odontología",
            "Facultad de Química Farmacéutica",
            "Facultad de Ciencias Agrarias",
            "Facultad Nacional de Salud Pública",
            "Facultad de Ciencias Farmacéuticas y Alimentarias",
    }).collect(Collectors.toMap(NormalizadorTexto::clave, v -> v));

    /**
     * Normaliza el nombre de una facultad: si coincide con el catálogo (ignorando
     * tildes y mayúsculas) devuelve el nombre oficial; si no, aplica formato de título.
     */
    public static String normalizarFacultad(String entrada) {
        if (entrada == null || entrada.isBlank()) {
            return null;
        }
        String canonica = FACULTADES.get(clave(entrada));
        return canonica != null ? canonica : tituloCaso(entrada);
    }

    /**
     * Normaliza una dependencia o departamento genérico aplicando formato de título.
     * (No existe un catálogo cerrado de departamentos, por lo que se unifica el formato.)
     */
    public static String normalizarDependencia(String entrada) {
        if (entrada == null || entrada.isBlank()) {
            return null;
        }
        return tituloCaso(entrada);
    }

    /** Clave de comparación: sin tildes, en minúscula y con espacios colapsados. */
    private static String clave(String texto) {
        return quitarTildes(texto).toLowerCase().replaceAll("\\s+", " ").trim();
    }

    /** Capitaliza cada palabra respetando conectores en minúscula (excepto la primera). */
    private static String tituloCaso(String texto) {
        String limpio = texto.replaceAll("\\s+", " ").trim();
        String[] palabras = limpio.split(" ");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < palabras.length; i++) {
            String palabra = palabras[i].toLowerCase();
            if (palabra.isEmpty()) {
                continue;
            }
            if (i > 0 && CONECTORES.contains(quitarTildes(palabra))) {
                sb.append(palabra);
            } else {
                sb.append(Character.toUpperCase(palabra.charAt(0))).append(palabra.substring(1));
            }
            if (i < palabras.length - 1) {
                sb.append(' ');
            }
        }
        return sb.toString();
    }

    private static String quitarTildes(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }
}
