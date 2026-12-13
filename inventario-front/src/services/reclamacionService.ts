import apiClient from './api';
import type { CrearReclamacionRequest, Pagina, Reclamacion, Traslado } from '../types';

/** Servicios del flujo de reclamaciones de bienes en poder de terceros. */
export const reclamacionService = {
  /** Crea una reclamación dirigida al responsable origen. */
  async crear(request: CrearReclamacionRequest): Promise<Reclamacion> {
    const { data } = await apiClient.post<Reclamacion>('/v1/reclamaciones', request);
    return data;
  },

  /** Lista las reclamaciones recibidas paginadas. */
  async recibidas(page = 0, size = 10): Promise<Pagina<Reclamacion>> {
    const { data } = await apiClient.get<Pagina<Reclamacion>>('/v1/reclamaciones/recibidas', {
      params: { page, size },
    });
    return data;
  },

  /** Cuenta las reclamaciones pendientes de la cuenta autenticada. */
  async contarPendientes(): Promise<number> {
    const { data } = await apiClient.get<{ pendientes: number }>(
      '/v1/reclamaciones/recibidas/pendientes/conteo',
    );
    return data.pendientes;
  },

  /** Genera la solicitud de traslado a partir de una reclamación pendiente. */
  async generarTraslado(id: number, numero?: string): Promise<Traslado> {
    const { data } = await apiClient.post<Traslado>(
      `/v1/reclamaciones/${id}/generar-traslado`,
      null,
      { params: numero ? { numero } : undefined },
    );
    return data;
  },

  /** Rechaza una reclamación pendiente. */
  async rechazar(id: number): Promise<Reclamacion> {
    const { data } = await apiClient.post<Reclamacion>(
      `/v1/reclamaciones/${id}/rechazar`,
    );
    return data;
  },
};
