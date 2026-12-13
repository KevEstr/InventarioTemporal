import apiClient from './api';
import type { CrearReintegroRequest, Pagina, Reintegro } from '../types';
import { descargarBlob, nombreDesdeContentDisposition } from '../utils/download';

/** Servicios del flujo de reintegro de bienes con trazabilidad por ticket. */
export const reintegroService = {
  /** Crea un reintegro de bienes propios (queda pendiente de ticket). */
  async crear(request: CrearReintegroRequest): Promise<Reintegro> {
    const { data } = await apiClient.post<Reintegro>('/v1/reintegros', request);
    return data;
  },

  /** Historial paginado de reintegros de la cuenta autenticada. */
  async historial(page = 0, size = 10): Promise<Pagina<Reintegro>> {
    const { data } = await apiClient.get<Pagina<Reintegro>>('/v1/reintegros', {
      params: { page, size },
    });
    return data;
  },

  /** Cuenta los reintegros pendientes de registrar ticket. */
  async contarPendientesTicket(): Promise<number> {
    const { data } = await apiClient.get<{ pendientes: number }>(
      '/v1/reintegros/pendientes-ticket/conteo',
    );
    return data.pendientes;
  },

  /** Registra el número de ticket y formaliza el reintegro. */
  async registrarTicket(id: number, numeroTicket: string): Promise<Reintegro> {
    const { data } = await apiClient.post<Reintegro>(`/v1/reintegros/${id}/ticket`, {
      numeroTicket,
    });
    return data;
  },

  /** Anula un reintegro pendiente y libera sus bienes. */
  async anular(id: number): Promise<Reintegro> {
    const { data } = await apiClient.post<Reintegro>(`/v1/reintegros/${id}/anular`);
    return data;
  },

  /** Descarga el documento Excel del reintegro. */
  async descargarDocumento(id: number): Promise<void> {
    const response = await apiClient.get(`/v1/reintegros/${id}/documento`, {
      responseType: 'blob',
    });
    const nombre = nombreDesdeContentDisposition(
      response.headers['content-disposition'],
      `Reintegro_${id}.xlsx`,
    );
    descargarBlob(response.data, nombre);
  },
};
