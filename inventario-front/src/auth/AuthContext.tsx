import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from 'react';
import { TOKEN_KEY } from '../services/api';
import { authService } from '../services/authService';
import type { LoginRequest, RegisterRequest, Usuario } from '../types';

interface AuthContextValue {
  usuario: Usuario | null;
  inicializando: boolean;
  login: (request: LoginRequest) => Promise<void>;
  register: (request: RegisterRequest) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [usuario, setUsuario] = useState<Usuario | null>(null);
  // Solo inicializamos si hay un token que validar; si no, no hay nada que esperar.
  const [inicializando, setInicializando] = useState(
    () => localStorage.getItem(TOKEN_KEY) !== null,
  );

  // Al cargar la app, si hay token guardado, recuperar la sesión.
  useEffect(() => {
    const token = localStorage.getItem(TOKEN_KEY);
    if (!token) {
      return;
    }
    let activo = true;
    authService
      .me()
      .then((u) => {
        if (activo) {
          setUsuario(u);
        }
      })
      .catch(() => localStorage.removeItem(TOKEN_KEY))
      .finally(() => {
        if (activo) {
          setInicializando(false);
        }
      });
    return () => {
      activo = false;
    };
  }, []);

  const login = useCallback(async (request: LoginRequest) => {
    const res = await authService.login(request);
    localStorage.setItem(TOKEN_KEY, res.token);
    setUsuario(res.usuario);
  }, []);

  const register = useCallback(async (request: RegisterRequest) => {
    const res = await authService.register(request);
    localStorage.setItem(TOKEN_KEY, res.token);
    setUsuario(res.usuario);
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY);
    setUsuario(null);
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({ usuario, inicializando, login, register, logout }),
    [usuario, inicializando, login, register, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth debe usarse dentro de un AuthProvider');
  }
  return ctx;
}
