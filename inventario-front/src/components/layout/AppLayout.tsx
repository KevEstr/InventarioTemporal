import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../../auth/AuthContext';

interface NavItem {
  to: string;
  label: string;
}

const navItems: NavItem[] = [
  { to: '/', label: 'Inicio' },
  { to: '/inventario', label: 'Mi inventario' },
  { to: '/revisar', label: 'Consultar bienes' },
  { to: '/reclamaciones', label: 'Reclamaciones' },
  { to: '/traslados', label: 'Traslados' },
  { to: '/reintegros', label: 'Reintegros' },
];

export function AppLayout() {
  const { usuario, logout } = useAuth();
  const iniciales = usuario
    ? `${usuario.nombres.charAt(0)}${usuario.apellidos.charAt(0)}`.toUpperCase()
    : '';

  return (
    <div className="flex min-h-screen flex-col">
      {/* Franja superior de identidad institucional */}
      <div className="bg-udea-800">
        <div className="mx-auto flex max-w-7xl items-center justify-between gap-4 px-4 py-3 sm:px-8 sm:py-4">
          {/* Marca + nombre del sistema */}
          <div className="flex items-center gap-3 sm:gap-4">
            <img
              src={`${import.meta.env.BASE_URL}escuela-idiomas_01.png`}
              alt="Universidad de Antioquia"
              className="h-10 sm:h-12"
            />
            <div className="border-l border-white/25 pl-3 sm:pl-4">
              <p className="text-base font-bold leading-tight text-white sm:text-lg">
                Sistema de Inventarios
              </p>
              <p className="hidden text-xs text-udea-200 sm:block">
                Administración de Bienes
              </p>
            </div>
          </div>

          {/* Usuario + salir */}
          <div className="flex items-center gap-3">
            {usuario && (
              <>
                <div
                  className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-udea-600 text-sm font-bold text-white"
                  title={`${usuario.nombres} ${usuario.apellidos}`}
                >
                  {iniciales}
                </div>
                <div className="hidden text-left md:block">
                  <p className="text-sm font-semibold leading-tight text-white">
                    {usuario.nombres} {usuario.apellidos}
                  </p>
                  <p className="text-xs text-udea-200">{usuario.correo}</p>
                </div>
              </>
            )}
            <button
              onClick={logout}
              className="rounded-lg border border-white/30 px-3 py-1.5 text-sm font-semibold text-white transition-colors hover:bg-white/10"
            >
              Salir
            </button>
          </div>
        </div>
      </div>

      {/* Navegación principal */}
      <nav className="sticky top-0 z-30 border-b border-ink-200 bg-udea-700 shadow-sm">
        <div className="mx-auto flex max-w-7xl gap-1 overflow-x-auto px-2 sm:px-6">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.to === '/'}
              className={({ isActive }) =>
                `whitespace-nowrap border-b-[3px] px-4 py-3.5 text-sm font-semibold transition-colors sm:px-5 sm:text-base ${
                  isActive
                    ? 'border-white text-white'
                    : 'border-transparent text-udea-100 hover:bg-udea-600 hover:text-white'
                }`
              }
            >
              {item.label}
            </NavLink>
          ))}
        </div>
      </nav>

      <main className="mx-auto w-full max-w-7xl flex-1 px-5 py-8 sm:px-8 sm:py-10">
        <Outlet />
      </main>

      <footer className="border-t border-ink-200 bg-white">
        <div className="mx-auto max-w-7xl px-5 py-5 text-center text-sm text-ink-400 sm:px-8">
          Sistema de Inventarios · División de Servicios Logísticos · Universidad de
          Antioquia
        </div>
      </footer>
    </div>
  );
}
