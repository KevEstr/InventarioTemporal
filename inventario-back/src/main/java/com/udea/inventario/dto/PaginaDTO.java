package com.udea.inventario.dto;

import java.util.List;

/**
 * Envuelve una página de resultados con metadata de paginación.
 * Uso genérico para cualquier listado paginado de la API.
 *
 * @param <T>        tipo de cada elemento
 * @param contenido  elementos de la página actual
 * @param pagina     número de página actual (base 0)
 * @param tamano     tamaño de página solicitado
 * @param total      total de elementos en todas las páginas
 * @param totalPaginas número total de páginas
 * @param primera    si es la primera página
 * @param ultima     si es la última página
 */
public record PaginaDTO<T>(
        List<T> contenido,
        int pagina,
        int tamano,
        long total,
        int totalPaginas,
        boolean primera,
        boolean ultima
) {
    /** Construye un PaginaDTO a partir de un {@code Page} de Spring Data. */
    public static <T> PaginaDTO<T> de(org.springframework.data.domain.Page<T> page) {
        return new PaginaDTO<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
