import { useState } from 'react';
import { PageHeader } from '../components/layout/PageHeader';
import { Card, CardBody } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { Modal } from '../components/ui/Modal';
import { BadgeEstadoReclamacion } from '../components/ui/Badge';
import { EmptyState, ErrorState, Spinner } from '../components/ui/States';
import { Paginador } from '../components/ui/Paginador';
import { useToast } from '../components/ui/toast';
import { usePagina } from '../hooks/usePagina';
import { reclamacionService } from '../services/reclamacionService';
import { getErrorMessage } from '../services/api';
import type { Reclamacion } from '../types';
import { formatearFechaHora, oGuion } from '../utils/format';

export function ReclamacionesPage() {
  const toast = useToast();
  const [procesando, setProcesando] = useState<number | null>(null);
  const [detalle, setDetalle] = useState<Reclamacion | null>(null);

  const { pagina, loading, error, paginaActual, irA, recargar } = usePagina(
    (p, s) => reclamacionService.recibidas(p, s),
    10,
  );

  // El backend ya devuelve solo PENDIENTES — usamos el contenido directamente.
  const reclamaciones = pagina?.contenido ?? [];

  const generarTraslado = async (reclamacion: Reclamacion) => {
    setProcesando(reclamacion.id);
    try {
      await reclamacionService.generarTraslado(reclamacion.id);
      toast.success('Traslado generado. Revíselo en la sección Traslados para enviarlo por correo.');
      setDetalle(null);
      recargar();
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setProcesando(null);
    }
  };

  const rechazar = async (reclamacion: Reclamacion) => {
    setProcesando(reclamacion.id);
    try {
      await reclamacionService.rechazar(reclamacion.id);
      toast.info('Reclamación rechazada.');
      setDetalle(null);
      recargar();
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setProcesando(null);
    }
  };

  return (
    <div>
      <PageHeader
        title="Reclamaciones recibidas"
        description="Personas que reportaron tener bienes que figuran a su nombre. Genere el traslado correspondiente o rechace la reclamación."
      />

      {loading && !pagina ? (
        <Spinner />
      ) : error ? (
        <ErrorState message={error} onRetry={recargar} />
      ) : reclamaciones.length === 0 && paginaActual === 0 ? (
        <Card>
          <CardBody>
            <EmptyState
              title="Sin reclamaciones pendientes"
              description="No tiene reclamaciones por atender."
            />
          </CardBody>
        </Card>
      ) : (
        <>
          <TablaReclamaciones
            reclamaciones={reclamaciones}
            procesando={procesando}
            onVerDetalle={setDetalle}
            onGenerar={generarTraslado}
            onRechazar={rechazar}
          />
          {pagina && (
            <Paginador
              paginaActual={paginaActual}
              totalPaginas={pagina.totalPaginas}
              total={pagina.total}
              tamano={pagina.tamano}
              onIr={irA}
              loading={loading}
            />
          )}
        </>
      )}

      {detalle && (
        <DetalleReclamacionModal
          reclamacion={detalle}
          procesando={procesando === detalle.id}
          onGenerar={() => generarTraslado(detalle)}
          onRechazar={() => rechazar(detalle)}
          onClose={() => setDetalle(null)}
        />
      )}
    </div>
  );
}

// ---------------------------------------------------------------------------
// Tabla
// ---------------------------------------------------------------------------

function TablaReclamaciones({
  reclamaciones,
  procesando,
  onVerDetalle,
  onGenerar,
  onRechazar,
}: {
  reclamaciones: Reclamacion[];
  procesando: number | null;
  onVerDetalle: (r: Reclamacion) => void;
  onGenerar: (r: Reclamacion) => void;
  onRechazar: (r: Reclamacion) => void;
}) {
  return (
    <div className="overflow-hidden rounded-xl border border-ink-200 shadow-sm">
      <div className="overflow-x-auto">
        <table className="min-w-full divide-y divide-ink-100 text-sm">
          <thead className="bg-udea-50">
            <tr>
              <th scope="col" className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wide text-udea-700">
                Bienes reclamados
              </th>
              <th scope="col" className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wide text-udea-700">
                Reclamante
              </th>
              <th scope="col" className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wide text-udea-700 whitespace-nowrap">
                Fecha
              </th>
              <th scope="col" className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wide text-udea-700">
                Estado
              </th>
              <th scope="col" className="px-6 py-4 text-right text-xs font-semibold uppercase tracking-wide text-udea-700">
                Acciones
              </th>
            </tr>
          </thead>
          <tbody className="divide-y divide-ink-100 bg-white">
            {reclamaciones.map((r) => (
              <FilaReclamacion
                key={r.id}
                reclamacion={r}
                procesando={procesando === r.id}
                onVerDetalle={() => onVerDetalle(r)}
                onGenerar={() => onGenerar(r)}
                onRechazar={() => onRechazar(r)}
              />
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

function FilaReclamacion({
  reclamacion,
  procesando,
  onVerDetalle,
  onGenerar,
  onRechazar,
}: {
  reclamacion: Reclamacion;
  procesando: boolean;
  onVerDetalle: () => void;
  onGenerar: () => void;
  onRechazar: () => void;
}) {
  const primerBien = reclamacion.items[0];
  const extras = reclamacion.items.length - 1;

  return (
    <tr className="align-middle hover:bg-udea-50/30 transition-colors">
      {/* Bienes — solo muestra el primero + conteo, clic abre modal */}
      <td className="px-6 py-4">
        <button
          onClick={onVerDetalle}
          className="group text-left"
        >
          <p className="font-semibold text-ink-900 group-hover:text-udea-700 transition-colors leading-snug">
            {oGuion(primerBien?.descripcion)}
          </p>
          {extras > 0 ? (
            <p className="mt-0.5 text-xs font-medium text-udea-600 group-hover:underline">
              +{extras} bien{extras > 1 ? 'es' : ''} más · Ver todos
            </p>
          ) : (
            <p className="mt-0.5 text-xs text-ink-400 font-mono">
              Inv. {oGuion(primerBien?.numeroInventario)}
            </p>
          )}
        </button>
      </td>

      {/* Reclamante */}
      <td className="px-6 py-4 whitespace-nowrap">
        <p className="font-medium text-ink-900">{reclamacion.reclamanteNombre}</p>
        {reclamacion.reclamanteCedula && (
          <p className="text-xs text-ink-400">C.C. {reclamacion.reclamanteCedula}</p>
        )}
      </td>

      {/* Fecha */}
      <td className="px-6 py-4 whitespace-nowrap text-ink-500">
        {formatearFechaHora(reclamacion.createdAt)}
      </td>

      {/* Estado */}
      <td className="px-6 py-4">
        <BadgeEstadoReclamacion estado={reclamacion.estado} />
      </td>

      {/* Acciones */}
      <td className="px-6 py-4">
        <div className="flex items-center justify-end gap-2 whitespace-nowrap">
          <button
            onClick={onVerDetalle}
            className="rounded-lg border border-ink-200 px-3 py-1.5 text-sm font-medium text-ink-600 hover:bg-ink-50 transition-colors"
          >
            Ver detalle
          </button>
          {reclamacion.estado === 'PENDIENTE' && (
            <>
              <button
                onClick={onRechazar}
                disabled={procesando}
                className="rounded-lg border border-ink-200 px-3 py-1.5 text-sm font-medium text-ink-600 hover:bg-ink-50 disabled:opacity-50 transition-colors"
              >
                Rechazar
              </button>
              <button
                onClick={onGenerar}
                disabled={procesando}
                className="rounded-lg bg-udea-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-udea-700 disabled:opacity-50 transition-colors"
              >
                {procesando ? 'Generando…' : 'Generar traslado'}
              </button>
            </>
          )}
        </div>
      </td>
    </tr>
  );
}

// ---------------------------------------------------------------------------
// Modal de detalle
// ---------------------------------------------------------------------------

function DetalleReclamacionModal({
  reclamacion,
  procesando,
  onGenerar,
  onRechazar,
  onClose,
}: {
  reclamacion: Reclamacion;
  procesando: boolean;
  onGenerar: () => void;
  onRechazar: () => void;
  onClose: () => void;
}) {
  const pendiente = reclamacion.estado === 'PENDIENTE';

  return (
    <Modal
      open
      title="Detalle de reclamación"
      onClose={onClose}
      footer={
        pendiente ? (
          <>
            <Button variant="outline" onClick={onRechazar} disabled={procesando}>
              Rechazar
            </Button>
            <Button onClick={onGenerar} loading={procesando}>
              Generar traslado
            </Button>
          </>
        ) : (
          <Button variant="outline" onClick={onClose}>
            Cerrar
          </Button>
        )
      }
    >
      <div className="space-y-5">
        {/* Reclamante */}
        <div className="flex items-start justify-between gap-4">
          <div>
            <p className="text-xs font-semibold uppercase tracking-wide text-ink-400">
              Reclamado por
            </p>
            <p className="mt-1 text-base font-semibold text-ink-900">
              {reclamacion.reclamanteNombre}
            </p>
            {reclamacion.reclamanteCedula && (
              <p className="text-sm text-ink-500">C.C. {reclamacion.reclamanteCedula}</p>
            )}
            {reclamacion.reclamanteUbicacion && (
              <p className="text-sm text-ink-500">{reclamacion.reclamanteUbicacion}</p>
            )}
            <p className="mt-1 text-sm text-ink-400">
              {formatearFechaHora(reclamacion.createdAt)}
            </p>
          </div>
          <BadgeEstadoReclamacion estado={reclamacion.estado} />
        </div>

        {reclamacion.observaciones && (
          <p className="rounded-lg bg-ink-50 px-4 py-3 text-sm italic text-ink-600">
            "{reclamacion.observaciones}"
          </p>
        )}

        {/* Lista de bienes */}
        <div>
          <p className="mb-3 text-xs font-semibold uppercase tracking-wide text-ink-400">
            Bienes reclamados ({reclamacion.items.length})
          </p>
          <div className="space-y-2">
            {reclamacion.items.map((item, i) => (
              <div
                key={i}
                className="flex items-start gap-3 rounded-lg border border-ink-200 bg-ink-50 px-4 py-3"
              >
                <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-md bg-udea-100">
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4 text-udea-600" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.8}>
                    <path strokeLinecap="round" strokeLinejoin="round" d="M20.25 7.5l-.625 10.632a2.25 2.25 0 01-2.247 2.118H6.622a2.25 2.25 0 01-2.247-2.118L3.75 7.5M10 11.25h4M3.375 7.5h17.25c.621 0 1.125-.504 1.125-1.125v-1.5c0-.621-.504-1.125-1.125-1.125H3.375c-.621 0-1.125.504-1.125 1.125v1.5c0 .621.504 1.125 1.125 1.125z" />
                  </svg>
                </div>
                <div className="min-w-0">
                  <p className="font-semibold text-ink-900 leading-snug">
                    {oGuion(item.descripcion)}
                  </p>
                  <div className="mt-1 flex flex-wrap gap-x-4 gap-y-0.5 text-xs text-ink-500">
                    <span>Inv. <span className="font-mono text-ink-700">{oGuion(item.numeroInventario)}</span></span>
                    <span>Código <span className="font-mono text-ink-700">{item.codigoActivo}</span></span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </Modal>
  );
}
