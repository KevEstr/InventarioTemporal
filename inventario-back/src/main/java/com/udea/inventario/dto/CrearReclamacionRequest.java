package com.udea.inventario.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Petición que crea una reclamación: la cuenta autenticada indica que tiene en su poder
 * bienes que figuran a nombre de otro responsable. Los datos del reclamante se toman de
 * la cuenta; aquí solo se indica el responsable origen, los bienes y una observación.
 *
 * @param responsableOrigenId responsable a cuyo nombre figuran los bienes
 * @param observaciones       comentario opcional
 * @param numerosInventario   números de inventario de los bienes reclamados
 */
public record CrearReclamacionRequest(
        @NotNull(message = "Debe indicar el responsable origen")
        Long responsableOrigenId,

        String observaciones,

        @NotNull(message = "Debe indicar los bienes que tiene en su poder")
        @NotEmpty(message = "Debe indicar al menos un bien")
        List<String> numerosInventario
) {
}
