import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from './AuthContext';
import { Spinner } from '../components/ui/States';

/** Permite el acceso solo a usuarios autenticados; si no, redirige al login. */
export function ProtectedRoute() {
  const { usuario, inicializando } = useAuth();
  const location = useLocation();

  if (inicializando) {
    return (
      <div className="flex min-h-screen items-center justify-center">
        <Spinner label="Cargando sesión…" />
      </div>
    );
  }

  if (!usuario) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  }

  return <Outlet />;
}
