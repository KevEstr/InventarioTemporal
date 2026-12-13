package com.udea.inventario.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Petición para crear un aviso de reintegro: la cuenta autenticada informa al
 * responsable destino que tiene bienes suyos en bodega y que debería generar el
 * reintegro.
 *
 * @param responsableDestinoId responsable a cuyo nombre figuran los bienes
 * @param observaciones        comentario opcional
 * @param numerosInventario    números de inventario de los bienes reportados
 */
public record CrearAvisoReintegroRequest(
        @NotNull(message = "Debe indicar el responsable destino")
        Long responsableDestinoId,

        String observaciones,

        @NotNull(message = "Debe indicar los bienes que tiene en su poder")
        @NotEmpty(message = "Debe indicar al menos un bien")
        List<String> numerosInventario
) {
}
