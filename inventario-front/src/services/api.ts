import axios, { AxiosError } from 'axios';
import type { ApiError } from '../types';

const API_BASE_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api';

export const TOKEN_KEY = 'inventario.token';

/** Cliente HTTP base apuntando al backend del sistema de inventarios. */
export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 30000,
});

/** Adjunta el token JWT (si existe) a cada petición. */
apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

/** Ante un 401, limpia la sesión y redirige al login (excepto en rutas de auth). */
apiClient.interceptors.response.use(
  (response) => response,
  (error: AxiosError) => {
    if (error.response?.status === 401) {
      const url = error.config?.url ?? '';
      // No interferir con peticiones de login/register
      if (!url.includes('/auth/login') && !url.includes('/auth/register')) {
        localStorage.removeItem(TOKEN_KEY);
        if (!window.location.hash.includes('/login')) {
          window.location.href = import.meta.env.BASE_URL + '#/login';
        }
      }
    }
    return Promise.reject(error);
  },
);

/**
 * Extrae un mensaje legible a partir de un error de axios, priorizando el cuerpo
 * estándar {@link ApiError} que devuelve el backend.
 */
export function getErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const axiosError = error as AxiosError<ApiError>;
    const data = axiosError.response?.data;
    if (data?.message) {
      const detalles = data.details?.length ? `: ${data.details.join(', ')}` : '';
      return `${data.message}${detalles}`;
    }
    if (axiosError.code === 'ERR_NETWORK') {
      return 'No se pudo conectar con el servidor. Verifique que el backend esté en ejecución.';
    }
    return axiosError.message;
  }
  if (error instanceof Error) {
    return error.message;
  }
  return 'Ocurrió un error inesperado.';
}

export default apiClient;
