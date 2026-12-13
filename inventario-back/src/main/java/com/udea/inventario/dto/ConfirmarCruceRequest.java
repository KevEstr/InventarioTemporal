package com.udea.inventario.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Petición para confirmar o rechazar manualmente cruces aproximados entre ítems de
 * traslado y bienes del Excel. El usuario envía la decisión completa sobre cada par.
 *
 * @param trasladoId identificador del traslado
 * @param pares      lista de decisiones (confirmadas y rechazadas)
 */
public record ConfirmarCruceRequest(
        @NotNull Long trasladoId,
        @NotNull List<ParConfirmadoDTO> pares
) {

    /**
     * Decisión individual sobre un par ítem-traslado ↔ bien-excel.
     *
     * @param itemTrasladoId        id del {@code TrasladoItem}
     * @param confirmado            {@code true} si el usuario acepta que son el mismo bien,
     *                              {@code false} si los rechaza
     * @param codigoActivoExcel     código de activo del bien en el Excel (requerido si confirmado)
     * @param numeroInventarioExcel número de inventario del bien en el Excel
     */
    public record ParConfirmadoDTO(
            @NotNull Long itemTrasladoId,
            boolean confirmado,
            String codigoActivoExcel,
            String numeroInventarioExcel
    ) {
    }
}
