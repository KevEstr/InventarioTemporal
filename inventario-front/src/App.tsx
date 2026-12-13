import { Route, Routes } from 'react-router-dom';
import { ProtectedRoute } from './auth/ProtectedRoute';
import { AppLayout } from './components/layout/AppLayout';
import { LoginPage } from './pages/auth/LoginPage';
import { RegisterPage } from './pages/auth/RegisterPage';
import { DashboardPage } from './pages/DashboardPage';
import { CargarInventarioPage } from './pages/CargarInventarioPage';
import { RevisarInventarioPage } from './pages/RevisarInventarioPage';
import { ReclamacionesPage } from './pages/ReclamacionesPage';
import { TrasladosPage } from './pages/TrasladosPage';
import { ReintegrosPage } from './pages/ReintegrosPage';
import { NotFoundPage } from './pages/NotFoundPage';

function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />

      <Route element={<ProtectedRoute />}>
        <Route element={<AppLayout />}>
          <Route index element={<DashboardPage />} />
          <Route path="inventario" element={<CargarInventarioPage />} />
          <Route path="revisar" element={<RevisarInventarioPage />} />
          <Route path="reclamaciones" element={<ReclamacionesPage />} />
          <Route path="traslados" element={<TrasladosPage />} />
          <Route path="reintegros" element={<ReintegrosPage />} />
          <Route path="*" element={<NotFoundPage />} />
        </Route>
      </Route>
    </Routes>
  );
}

export default App;
