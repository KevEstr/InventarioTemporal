package com.udea.inventario.dto;

import com.udea.inventario.domain.enums.EstadoBien;
import com.udea.inventario.domain.enums.MotivoCustodia;

import java.time.Instant;
import java.util.List;

/**
 * Historial completo de un bien: información actual + línea de tiempo de eventos.
 *
 * @param bien   datos actuales del bien
 * @param eventos lista cronológica de eventos (de más antiguo a más reciente)
 */
public record HistorialBienDTO(
        ResumenBienDTO bien,
        List<EventoDTO> eventos
) {

    /**
     * Resumen con los datos de identificación y estado actual del bien.
     */
    public record ResumenBienDTO(
            Long id,
            String codigoActivo,
            String numeroInventario,
            String descripcion,
            String marca,
            String serial,
            EstadoBien estado,
            String responsableActualNombre
    ) {
    }

    /**
     * Un evento en la línea de tiempo del bien.
     *
     * @param tipo                 motivo del evento
     * @param fecha                cuándo ocurrió
     * @param responsableAnterior  nombre del responsable que entregó (null en carga inicial)
     * @param responsableNuevo     nombre del responsable que recibió
     * @param documentoReferencia  número de traslado, ticket, etc.
     * @param observaciones        contexto adicional
     */
    public record EventoDTO(
            MotivoCustodia tipo,
            Instant fecha,
            String responsableAnterior,
            String responsableNuevo,
            String documentoReferencia,
            String observaciones
    ) {
    }
}
