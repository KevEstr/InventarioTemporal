import apiClient from './api';
import type { CrearTrasladoRequest, Pagina, Traslado } from '../types';
import { descargarBlob, nombreDesdeContentDisposition } from '../utils/download';

/** Servicios para gestionar solicitudes de traslado. */
export const trasladoService = {
  /** Traslados paginados en los que participa la cuenta autenticada. */
  async listar(
    page = 0,
    size = 10,
    rol?: 'ORIGEN' | 'DESTINO',
    historial = false,
  ): Promise<Pagina<Traslado>> {
    const { data } = await apiClient.get<Pagina<Traslado>>('/v1/traslados', {
      params: { page, size, historial, ...(rol ? { rol } : {}) },
    });
    return data;
  },

  async obtener(id: number): Promise<Traslado> {
    const { data } = await apiClient.get<Traslado>(`/v1/traslados/${id}`);
    return data;
  },

  async crear(request: CrearTrasladoRequest): Promise<Traslado> {
    const { data } = await apiClient.post<Traslado>('/v1/traslados', request);
    return data;
  },

  async enviar(id: number): Promise<Traslado> {
    const { data } = await apiClient.post<Traslado>(`/v1/traslados/${id}/enviar`);
    return data;
  },

  /** Descarga el documento Excel del traslado en el navegador. */
  async descargarDocumento(id: number): Promise<void> {
    const response = await apiClient.get(`/v1/traslados/${id}/documento`, {
      responseType: 'blob',
    });
    const nombre = nombreDesdeContentDisposition(
      response.headers['content-disposition'],
      `Traslado_${id}.xlsx`,
    );
    descargarBlob(response.data, nombre);
  },
};
