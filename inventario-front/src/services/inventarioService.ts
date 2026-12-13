import apiClient from './api';
import type { Bien, CargaInventarioResult, HistorialBien, TrasladoCompletado } from '../types';

/** Servicios relacionados con la carga y consulta de inventarios (Control de Bienes). */
export const inventarioService = {
  /** Sube un archivo Excel «Control de Bienes» de la cuenta autenticada. */
  async cargar(archivo: File): Promise<CargaInventarioResult> {
    const formData = new FormData();
    formData.append('archivo', archivo);
    const { data } = await apiClient.post<CargaInventarioResult>(
      '/v1/inventarios/cargar',
      formData,
      { headers: { 'Content-Type': 'multipart/form-data' } },
    );
    return data;
  },

  /**
   * Envía las decisiones completas (confirmadas y rechazadas) sobre pares de cruce
   * aproximado. El backend cierra el traslado cuando todos los ítems tienen decisión.
   */
  async confirmarCruce(
    trasladoId: number,
    pares: Array<{
      itemTrasladoId: number;
      confirmado: boolean;
      codigoActivoExcel?: string | null;
      numeroInventarioExcel?: string | null;
    }>,
  ): Promise<TrasladoCompletado | null> {
    const { data } = await apiClient.post<TrasladoCompletado | null>(
      '/v1/inventarios/confirmar-cruce',
      { trasladoId, pares },
    );
    return data;
  },

  /** Lista los bienes a cargo de la cuenta autenticada. */
  async misBienes(): Promise<Bien[]> {
    const { data } = await apiClient.get<Bien[]>('/v1/inventarios/mis-bienes');
    return data;
  },

  /** Busca bienes por número de inventario, descripción, serial o código activo. */
  async buscar(termino: string): Promise<Bien[]> {
    const { data } = await apiClient.get<Bien[]>('/v1/inventarios/buscar', {
      params: { q: termino.trim() },
    });
    return data;
  },

  /** Lista los bienes a cargo de un responsable (para consultar su inventario). */
  async bienesDeResponsable(responsableId: number): Promise<Bien[]> {
    const { data } = await apiClient.get<Bien[]>(
      `/v1/inventarios/responsables/${responsableId}/bienes`,
    );
    return data;
  },

  /** Actualiza la nota de quién tiene el bien y dónde. */
  async actualizarTenedor(
    bienId: number,
    tenedorNombre: string | null,
    tenedorUbicacion: string | null,
  ): Promise<Bien> {
    const { data } = await apiClient.post<Bien>(
      `/v1/inventarios/bienes/${bienId}/tenedor`,
      { tenedorNombre, tenedorUbicacion },
    );
    return data;
  },
  /** Obtiene el historial de custodia de un bien. */
  async historial(bienId: number): Promise<HistorialBien> {
    const { data } = await apiClient.get<HistorialBien>(
      `/v1/inventarios/bienes/${bienId}/historial`,
    );
    return data;
  },
};
