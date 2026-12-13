import apiClient from './api';
import type { ActualizarContactoRequest, Responsable } from '../types';

/** Servicios de consulta de responsables y datos de contacto de la cuenta. */
export const responsableService = {
  async listar(): Promise<Responsable[]> {
    const { data } = await apiClient.get<Responsable[]>('/v1/responsables');
    return data;
  },

  async obtener(id: number): Promise<Responsable> {
    const { data } = await apiClient.get<Responsable>(`/v1/responsables/${id}`);
    return data;
  },

  async actualizarMiContacto(
    request: ActualizarContactoRequest,
  ): Promise<Responsable> {
    const { data } = await apiClient.put<Responsable>(
      '/v1/responsables/me/contacto',
      request,
    );
    return data;
  },
};
