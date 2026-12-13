import type { EstadoBien, EstadoReclamacion, EstadoReintegro, EstadoTraslado } from '../../types';
import {
  etiquetaEstadoBien,
  etiquetaEstadoReclamacion,
  etiquetaEstadoReintegro,
  etiquetaEstadoTraslado,
} from '../../utils/format';

type Tone = 'neutral' | 'green' | 'amber' | 'blue' | 'red';

const toneClasses: Record<Tone, string> = {
  neutral: 'bg-ink-100 text-ink-700 border-ink-200',
  green: 'bg-udea-50 text-udea-800 border-udea-200',
  amber: 'bg-amber-50 text-amber-800 border-amber-200',
  blue: 'bg-sky-50 text-sky-800 border-sky-200',
  red: 'bg-red-50 text-red-700 border-red-200',
};

interface BadgeProps {
  tone?: Tone;
  children: React.ReactNode;
}

export function Badge({ tone = 'neutral', children }: BadgeProps) {
  return (
    <span
      className={`inline-flex items-center rounded-full border px-3 py-1 text-sm font-semibold ${toneClasses[tone]}`}
    >
      {children}
    </span>
  );
}

const toneBien: Record<EstadoBien, Tone> = {
  ACTIVO: 'green',
  EN_TRASLADO: 'amber',
  TRASLADADO: 'blue',
  REINTEGRADO: 'neutral',
  DADO_DE_BAJA: 'red',
};

export function BadgeEstadoBien({ estado }: { estado: EstadoBien }) {
  return <Badge tone={toneBien[estado]}>{etiquetaEstadoBien[estado]}</Badge>;
}

const toneTraslado: Record<EstadoTraslado, Tone> = {
  BORRADOR: 'neutral',
  ENVIADO: 'amber',
  COMPLETADO: 'green',
  ANULADO: 'red',
};

export function BadgeEstadoTraslado({ estado }: { estado: EstadoTraslado }) {
  return <Badge tone={toneTraslado[estado]}>{etiquetaEstadoTraslado[estado]}</Badge>;
}

const toneReclamacion: Record<EstadoReclamacion, Tone> = {
  PENDIENTE: 'amber',
  ATENDIDA: 'green',
  RECHAZADA: 'red',
};

export function BadgeEstadoReclamacion({ estado }: { estado: EstadoReclamacion }) {
  return (
    <Badge tone={toneReclamacion[estado]}>{etiquetaEstadoReclamacion[estado]}</Badge>
  );
}

const toneReintegro: Record<EstadoReintegro, Tone> = {
  PENDIENTE_TICKET: 'amber',
  REINTEGRADO: 'green',
  ANULADO: 'red',
};

export function BadgeEstadoReintegro({ estado }: { estado: EstadoReintegro }) {
  return (
    <Badge tone={toneReintegro[estado]}>{etiquetaEstadoReintegro[estado]}</Badge>
  );
}
