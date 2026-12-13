package com.udea.inventario.dto;

import java.util.List;

/**
 * Candidato de cruce aproximado: un traslado que no pudo completarse con el cruce
 * exacto pero cuyos ítems tienen alta similitud con bienes del Excel cargado.
 *
 * <p>El usuario decide si confirma o rechaza cada par individualmente.</p>
 *
 * @param trasladoId  identificador del traslado
 * @param numero      número del traslado, puede ser {@code null}
 * @param origen      nombre del responsable origen
 * @param destino     nombre del responsable destino
 * @param pares       pares ítem-traslado ↔ bien-excel con posible coincidencia
 */
public record CandidatoCruceDTO(
        Long trasladoId,
        String numero,
        String origen,
        String destino,
        List<ParCandidatoDTO> pares
) {

    /**
     * Par individual: ítem del traslado vs. bien más similar encontrado en el Excel.
     *
     * @param itemTrasladoId          id del {@code TrasladoItem}
     * @param codigoActivoTraslado    código de activo registrado en el traslado
     * @param numeroInventarioTraslado número de inventario registrado en el traslado
     * @param descripcionTraslado     descripción del bien en el traslado
     * @param codigoActivoExcel       código de activo leído del Excel
     * @param numeroInventarioExcel   número de inventario leído del Excel
     * @param descripcionExcel        descripción leída del Excel
     * @param similitudCodigo         distancia Levenshtein entre códigos de activo
     * @param similitudInventario     distancia Levenshtein entre números de inventario
     */
    public record ParCandidatoDTO(
            Long itemTrasladoId,
            String codigoActivoTraslado,
            String numeroInventarioTraslado,
            String descripcionTraslado,
            String codigoActivoExcel,
            String numeroInventarioExcel,
            String descripcionExcel,
            int similitudCodigo,
            int similitudInventario
    ) {
    }
}
