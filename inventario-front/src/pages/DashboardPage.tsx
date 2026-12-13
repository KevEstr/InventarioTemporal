import { Link } from 'react-router-dom';
import { Button } from '../components/ui/Button';
import { useAuth } from '../auth/AuthContext';
import { useAsync } from '../hooks/useAsync';
import { trasladoService } from '../services/trasladoService';
import { reclamacionService } from '../services/reclamacionService';
import { reintegroService } from '../services/reintegroService';

const pasos = [
  { numero: 1, titulo: 'Carga', detalle: 'Sube el inventario en Excel.' },
  { numero: 2, titulo: 'Revisión', detalle: 'Reportan bienes a su nombre.' },
  { numero: 3, titulo: 'Solicitud', detalle: 'Genera el traslado.' },
  { numero: 4, titulo: 'Envío', detalle: 'Se envía por correo.' },
  { numero: 5, titulo: 'Cruce', detalle: 'Se reasigna automáticamente.' },
];

const iconos = [
  <svg xmlns="http://www.w3.org/2000/svg" className="h-8 w-8 text-udea-600" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.5}><path strokeLinecap="round" strokeLinejoin="round" d="M3 16.5v2.25A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75V16.5m-13.5-9L12 3m0 0l4.5 4.5M12 3v13.5" /></svg>,
  <svg xmlns="http://www.w3.org/2000/svg" className="h-8 w-8 text-udea-600" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.5}><path strokeLinecap="round" strokeLinejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z" /></svg>,
  <svg xmlns="http://www.w3.org/2000/svg" className="h-8 w-8 text-udea-600" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.5}><path strokeLinecap="round" strokeLinejoin="round" d="M19.5 14.25v-2.625a3.375 3.375 0 00-3.375-3.375h-1.5A1.125 1.125 0 0113.5 7.125v-1.5a3.375 3.375 0 00-3.375-3.375H8.25m2.25 0H5.625c-.621 0-1.125.504-1.125 1.125v17.25c0 .621.504 1.125 1.125 1.125h12.75c.621 0 1.125-.504 1.125-1.125V11.25a9 9 0 00-9-9z" /></svg>,
  <svg xmlns="http://www.w3.org/2000/svg" className="h-8 w-8 text-udea-600" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.5}><path strokeLinecap="round" strokeLinejoin="round" d="M21.75 6.75v10.5a2.25 2.25 0 01-2.25 2.25h-15a2.25 2.25 0 01-2.25-2.25V6.75m19.5 0A2.25 2.25 0 0019.5 4.5h-15a2.25 2.25 0 00-2.25 2.25m19.5 0v.243a2.25 2.25 0 01-1.07 1.916l-7.5 4.615a2.25 2.25 0 01-2.36 0L3.32 8.91a2.25 2.25 0 01-1.07-1.916V6.75" /></svg>,
  <svg xmlns="http://www.w3.org/2000/svg" className="h-8 w-8 text-udea-600" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.5}><path strokeLinecap="round" strokeLinejoin="round" d="M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>,
];

export function DashboardPage() {
  const { usuario } = useAuth();
  const traslados = useAsync(() => trasladoService.listar(), []);
  const reclamacionesPendientes = useAsync(() => reclamacionService.contarPendientes(), []);
  const reintegrosPendientes = useAsync(() => reintegroService.contarPendientesTicket(), []);

  const trasladosPendientes =
    (traslados.data?.contenido ?? []).filter((t) => t.estado === 'BORRADOR' || t.estado === 'ENVIADO').length ?? 0;
  const reclamaciones = reclamacionesPendientes.data ?? 0;
  const reintegros = reintegrosPendientes.data ?? 0;

  const hayPendientes = trasladosPendientes > 0 || reclamaciones > 0 || reintegros > 0;

  return (
    <div className="space-y-12">
      {/* Hero */}
      <section className="rounded-xl bg-udea-700 px-8 py-10 shadow-sm lg:px-10 lg:py-12">
        <div className="grid gap-10 lg:grid-cols-[1.8fr_1fr] lg:items-center">
          <div className="text-white">
            <h2 className="text-2xl font-bold leading-snug">
              Hola, {usuario?.nombres ?? 'bienvenido'}
            </h2>
            <p className="mt-3 max-w-lg text-sm text-udea-100">
              Desde aquí puede gestionar tus bienes, traslados y reclamaciones.
            </p>
            <div className="mt-6 flex flex-wrap gap-3">
              <Link to="/inventario">
                <Button variant="secondary">Cargar inventario</Button>
              </Link>
              <Link to="/revisar">
                <Button className="border border-white/40 bg-transparent text-white hover:bg-udea-600">
                  Revisar inventario
                </Button>
              </Link>
            </div>
          </div>

          <div className="space-y-2.5">
            {trasladosPendientes > 0 && (
              <NotificacionLinea
                to="/traslados"
                mensaje={`${trasladosPendientes} traslado${trasladosPendientes > 1 ? 's' : ''} pendiente${trasladosPendientes > 1 ? 's' : ''}`}
                valor={trasladosPendientes}
              />
            )}
            {reclamaciones > 0 && (
              <NotificacionLinea
                to="/reclamaciones"
                mensaje={`${reclamaciones} reclamación${reclamaciones > 1 ? 'es' : ''} por atender`}
                valor={reclamaciones}
              />
            )}
            {reintegros > 0 && (
              <NotificacionLinea
                to="/reintegros"
                mensaje={`${reintegros} reintegro${reintegros > 1 ? 's' : ''} sin ticket`}
                valor={reintegros}
              />
            )}
            {!hayPendientes && (
              <div className="flex items-center justify-between rounded-lg border border-white/15 bg-white/10 px-5 py-3">
                <span className="text-sm text-udea-50">Sin pendientes</span>
                <span className="text-xl font-bold text-white">✓</span>
              </div>
            )}
          </div>
        </div>
      </section>

      {/* Flujo */}
      <section className="rounded-xl border border-ink-200 bg-white px-6 py-7 shadow-sm">
        <h3 className="mb-6 text-center text-2xl font-bold text-ink-900">
          ¿Cómo funciona?
        </h3>

        <div className="flex flex-col items-stretch gap-0 lg:flex-row lg:items-center lg:justify-center">
          {pasos.map((paso, i) => (
            <div key={paso.numero} className="flex items-center">
              <div className="flex flex-1 items-center gap-4 rounded-xl bg-udea-50 px-5 py-4 lg:flex-col lg:gap-2 lg:px-6 lg:py-5 lg:text-center">
                <div className="flex h-12 w-12 shrink-0 items-center justify-center">
                  {iconos[i]}
                </div>
                <div>
                  <h4 className="text-sm font-bold text-ink-900">{paso.titulo}</h4>
                  <p className="text-sm text-ink-500">{paso.detalle}</p>
                </div>
              </div>

              {i < pasos.length - 1 && (
                <span
                  aria-hidden="true"
                  className="mx-2 hidden shrink-0 text-lg font-bold text-udea-400 lg:block"
                >
                  →
                </span>
              )}
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}

function NotificacionLinea({
  to,
  mensaje,
  valor,
}: {
  to: string;
  mensaje: string;
  valor: number;
}) {
  return (
    <Link
      to={to}
      className="flex items-center justify-between rounded-lg border border-white/15 bg-white/10 px-5 py-3 transition-colors hover:bg-white/20"
    >
      <span className="flex items-center gap-2 text-sm text-udea-50">
        <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4 shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
          <path strokeLinecap="round" strokeLinejoin="round" d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" />
        </svg>
        {mensaje}
      </span>
      <span className="text-xl font-bold text-white">{valor}</span>
    </Link>
  );
}
