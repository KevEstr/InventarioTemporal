import { useEffect, useState } from 'react';
import { Modal } from '../ui/Modal';
import { Spinner, ErrorState } from '../ui/States';
import { inventarioService } from '../../services/inventarioService';
import { getErrorMessage } from '../../services/api';
import type { EventoCustodia, HistorialBien, MotivoCustodia } from '../../types';
import { formatearFechaHora, oGuion } from '../../utils/format';

interface Props {
  bienId: number;
  onClose: () => void;
}

export function HistorialBienModal({ bienId, onClose }: Props) {
  const [historial, setHistorial] = useState<HistorialBien | null>(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelado = false;
    setCargando(true);
    setError(null);
    inventarioService
      .historial(bienId)
      .then((data) => { if (!cancelado) { setHistorial(data); setCargando(false); } })
      .catch((err) => { if (!cancelado) { setError(getErrorMessage(err)); setCargando(false); } });
    return () => { cancelado = true; };
  }, [bienId]);

  return (
    <Modal
      open
      title="Historial de custodia"
      onClose={onClose}
      size="lg"
      footer={
        <button
          onClick={onClose}
          className="rounded-lg border border-ink-200 px-4 py-2 text-sm font-medium text-ink-600 hover:bg-ink-50 transition-colors"
        >
          Cerrar
        </button>
      }
    >
      {cargando ? (
        <Spinner />
      ) : error ? (
        <ErrorState message={error} />
      ) : historial ? (
        <div className="space-y-6">
          {/* Encabezado del bien */}
          <div className="rounded-xl border border-ink-200 bg-ink-50 px-5 py-4">
            <div className="flex items-start justify-between gap-4">
              <div>
                <p className="text-base font-semibold text-ink-900">
                  {oGuion(historial.bien.descripcion)}
                </p>
                <div className="mt-1.5 flex flex-wrap gap-x-5 gap-y-1 text-sm text-ink-500">
                  <span>Código <span className="font-mono text-ink-700">{historial.bien.codigoActivo}</span></span>
                  <span>Inv. <span className="font-mono text-ink-700">{oGuion(historial.bien.numeroInventario)}</span></span>
                  {historial.bien.marca && <span>Marca <span className="text-ink-700">{historial.bien.marca}</span></span>}
                  {historial.bien.serial && <span>Serial <span className="font-mono text-ink-700">{historial.bien.serial}</span></span>}
                </div>
              </div>
              <EstadoBienBadge estado={historial.bien.estado} />
            </div>
            <div className="mt-3 flex items-center gap-2 text-sm">
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4 text-udea-600" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                <path strokeLinecap="round" strokeLinejoin="round" d="M15.75 6a3.75 3.75 0 1 1-7.5 0 3.75 3.75 0 0 1 7.5 0ZM4.501 20.118a7.5 7.5 0 0 1 14.998 0A17.933 17.933 0 0 1 12 21.75c-2.676 0-5.216-.584-7.499-1.632Z" />
              </svg>
              <span className="text-ink-500">Responsable actual:</span>
              <span className="font-semibold text-ink-900">{oGuion(historial.bien.responsableActualNombre)}</span>
            </div>
          </div>

          {/* Línea de tiempo */}
          {historial.eventos.length === 0 ? (
            <p className="text-center text-sm text-ink-400 py-4">
              No hay eventos registrados para este bien.
            </p>
          ) : (
            <div>
              <p className="mb-4 text-xs font-semibold uppercase tracking-wide text-ink-400">
                Línea de tiempo · {historial.eventos.length} evento{historial.eventos.length > 1 ? 's' : ''}
              </p>
              <ol className="relative border-l border-ink-200 pl-6 space-y-0">
                {historial.eventos.map((evento, i) => (
                  <EventoItem
                    key={i}
                    evento={evento}
                    esUltimo={i === historial.eventos.length - 1}
                  />
                ))}
              </ol>
            </div>
          )}
        </div>
      ) : null}
    </Modal>
  );
}

function EventoItem({ evento, esUltimo }: { evento: EventoCustodia; esUltimo: boolean }) {
  const config = configEvento[evento.tipo];
  return (
    <li className={`relative pb-6 ${esUltimo ? 'pb-0' : ''}`}>
      {/* Dot */}
      <div className={`absolute -left-[1.65rem] flex h-6 w-6 items-center justify-center rounded-full border-2 border-white ${config.dotBg}`}>
        {config.icon}
      </div>

      <div className={`rounded-xl border p-4 ${config.cardBorder} ${config.cardBg}`}>
        {/* Tipo + fecha */}
        <div className="flex items-center justify-between gap-4 flex-wrap">
          <span className={`text-xs font-semibold uppercase tracking-wide ${config.labelColor}`}>
            {config.label}
          </span>
          <span className="text-xs text-ink-400 whitespace-nowrap">
            {formatearFechaHora(evento.fecha)}
          </span>
        </div>

        {/* Flecha de custodia */}
        <div className="mt-3 flex items-center gap-3">
          {evento.responsableAnterior ? (
            <>
              <PersonaChip nombre={evento.responsableAnterior} dimmed />
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4 shrink-0 text-ink-300" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                <path strokeLinecap="round" strokeLinejoin="round" d="M13.5 4.5 21 12m0 0-7.5 7.5M21 12H3" />
              </svg>
            </>
          ) : (
            <span className="text-xs text-ink-400 italic">Registro inicial</span>
          )}
          {evento.responsableAnterior && (
            <PersonaChip nombre={evento.responsableNuevo} />
          )}
          {!evento.responsableAnterior && (
            <PersonaChip nombre={evento.responsableNuevo} />
          )}
        </div>

        {/* Documento + observaciones */}
        <div className="mt-2 flex flex-wrap gap-x-4 gap-y-1">
          {evento.documentoReferencia && (
            <p className="text-xs text-ink-500">
              Documento: <span className="font-mono font-medium text-ink-700">{evento.documentoReferencia}</span>
            </p>
          )}
          {evento.observaciones && (
            <p className="text-xs text-ink-400 italic">{evento.observaciones}</p>
          )}
        </div>
      </div>
    </li>
  );
}

function PersonaChip({ nombre, dimmed }: { nombre: string; dimmed?: boolean }) {
  return (
    <span className={`inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-xs font-medium ${
      dimmed ? 'bg-ink-100 text-ink-500' : 'bg-udea-50 text-udea-800'
    }`}>
      <svg xmlns="http://www.w3.org/2000/svg" className="h-3 w-3" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
        <path strokeLinecap="round" strokeLinejoin="round" d="M15.75 6a3.75 3.75 0 1 1-7.5 0 3.75 3.75 0 0 1 7.5 0ZM4.501 20.118a7.5 7.5 0 0 1 14.998 0A17.933 17.933 0 0 1 12 21.75c-2.676 0-5.216-.584-7.499-1.632Z" />
      </svg>
      {nombre}
    </span>
  );
}

function EstadoBienBadge({ estado }: { estado: string }) {
  const map: Record<string, { label: string; classes: string }> = {
    ACTIVO:        { label: 'Activo',       classes: 'bg-udea-50 text-udea-800 border-udea-200' },
    EN_TRASLADO:   { label: 'En traslado',  classes: 'bg-amber-50 text-amber-800 border-amber-200' },
    TRASLADADO:    { label: 'Trasladado',   classes: 'bg-sky-50 text-sky-800 border-sky-200' },
    REINTEGRADO:   { label: 'Reintegrado',  classes: 'bg-ink-100 text-ink-600 border-ink-200' },
    DADO_DE_BAJA:  { label: 'Dado de baja', classes: 'bg-red-50 text-red-700 border-red-200' },
  };
  const cfg = map[estado] ?? { label: estado, classes: 'bg-ink-100 text-ink-600 border-ink-200' };
  return (
    <span className={`shrink-0 rounded-full border px-3 py-1 text-xs font-semibold ${cfg.classes}`}>
      {cfg.label}
    </span>
  );
}

const configEvento: Record<MotivoCustodia, {
  label: string;
  labelColor: string;
  dotBg: string;
  cardBg: string;
  cardBorder: string;
  icon: React.ReactNode;
}> = {
  CARGA_INICIAL: {
    label: 'Registro inicial',
    labelColor: 'text-ink-500',
    dotBg: 'bg-ink-300',
    cardBg: 'bg-ink-50',
    cardBorder: 'border-ink-200',
    icon: (
      <svg xmlns="http://www.w3.org/2000/svg" className="h-3 w-3 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2.5}>
        <path strokeLinecap="round" strokeLinejoin="round" d="M3 16.5v2.25A2.25 2.25 0 0 0 5.25 21h13.5A2.25 2.25 0 0 0 21 18.75V16.5m-13.5-9L12 3m0 0 4.5 4.5M12 3v13.5" />
      </svg>
    ),
  },
  TRASLADO: {
    label: 'Traslado',
    labelColor: 'text-udea-700',
    dotBg: 'bg-udea-500',
    cardBg: 'bg-udea-50/60',
    cardBorder: 'border-udea-200',
    icon: (
      <svg xmlns="http://www.w3.org/2000/svg" className="h-3 w-3 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2.5}>
        <path strokeLinecap="round" strokeLinejoin="round" d="M13.5 4.5 21 12m0 0-7.5 7.5M21 12H3" />
      </svg>
    ),
  },
  REINTEGRO: {
    label: 'Reintegro',
    labelColor: 'text-sky-700',
    dotBg: 'bg-sky-400',
    cardBg: 'bg-sky-50/60',
    cardBorder: 'border-sky-200',
    icon: (
      <svg xmlns="http://www.w3.org/2000/svg" className="h-3 w-3 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2.5}>
        <path strokeLinecap="round" strokeLinejoin="round" d="m15 15-6 6m0 0-6-6m6 6V9a6 6 0 0 1 12 0v3" />
      </svg>
    ),
  },
};
