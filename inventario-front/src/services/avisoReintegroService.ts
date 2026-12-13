import apiClient from './api';
import type { AvisoReintegro, CrearAvisoReintegroRequest, Reintegro } from '../types';

/** Servicios del flujo de avisos de reintegro. */
export const avisoReintegroService = {
  /** Crea un aviso de reintegro dirigido al dueño de los bienes. */
  async crear(request: CrearAvisoReintegroRequest): Promise<AvisoReintegro> {
    const { data } = await apiClient.post<AvisoReintegro>('/v1/avisos-reintegro', request);
    return data;
  },

  /** Lista los avisos recibidos por la cuenta autenticada. */
  async recibidos(): Promise<AvisoReintegro[]> {
    const { data } = await apiClient.get<AvisoReintegro[]>('/v1/avisos-reintegro/recibidos');
    return data;
  },

  /** Cuenta los avisos pendientes. */
  async contarPendientes(): Promise<number> {
    const { data } = await apiClient.get<{ pendientes: number }>(
      '/v1/avisos-reintegro/recibidos/pendientes/conteo',
    );
    return data.pendientes;
  },

  /** Acepta el aviso y genera el reintegro automáticamente. */
  async generarReintegro(id: number): Promise<Reintegro> {
    const { data } = await apiClient.post<Reintegro>(
      `/v1/avisos-reintegro/${id}/generar-reintegro`,
    );
    return data;
  },

  /** Rechaza un aviso pendiente. */
  async rechazar(id: number): Promise<AvisoReintegro> {
    const { data } = await apiClient.post<AvisoReintegro>(
      `/v1/avisos-reintegro/${id}/rechazar`,
    );
    return data;
  },
};
