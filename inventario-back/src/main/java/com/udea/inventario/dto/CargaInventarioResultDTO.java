package com.udea.inventario.dto;

import java.util.List;

/**
 * Resultado de cargar/actualizar un «Control de Bienes».
 *
 * @param responsable           responsable dueño del inventario cargado
 * @param totalLeidos           bienes leídos del archivo
 * @param nuevos                bienes que no existían y fueron creados
 * @param actualizados          bienes existentes cuyos datos se refrescaron
 * @param trasladosCompletados  traslados completados automáticamente (cruce exacto)
 * @param candidatosCruce       traslados con posibles coincidencias aproximadas que
 *                              el usuario debe confirmar o rechazar manualmente
 */
public record CargaInventarioResultDTO(
        ResponsableDTO responsable,
        int totalLeidos,
        int nuevos,
        int actualizados,
        List<TrasladoCompletadoDTO> trasladosCompletados,
        List<CandidatoCruceDTO> candidatosCruce
) {

    /** Resumen de un traslado completado durante el cruce automático exacto. */
    public record TrasladoCompletadoDTO(
            Long trasladoId,
            String numero,
            String origen,
            String destino,
            int bienesTransferidos
    ) {
    }
}
