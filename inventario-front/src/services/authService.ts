import apiClient from './api';
import type { AuthResponse, LoginRequest, RegisterRequest, Usuario } from '../types';

/** Servicios de autenticación: registro, inicio de sesión y sesión actual. */
export const authService = {
  async login(request: LoginRequest): Promise<AuthResponse> {
    const { data } = await apiClient.post<AuthResponse>('/v1/auth/login', request);
    return data;
  },

  async register(request: RegisterRequest): Promise<AuthResponse> {
    const { data } = await apiClient.post<AuthResponse>('/v1/auth/register', request);
    return data;
  },

  async me(): Promise<Usuario> {
    const { data } = await apiClient.get<Usuario>('/v1/auth/me');
    return data;
  },
};
