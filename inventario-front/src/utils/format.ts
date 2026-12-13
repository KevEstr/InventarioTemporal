import type { EstadoBien, EstadoReclamacion, EstadoReintegro, EstadoTraslado } from '../types';

/** Formatea una fecha ISO (YYYY-MM-DD) a formato local legible. */
export function formatearFecha(valor: string | null | undefined): string {
  if (!valor) {
    return '—';
  }
  const fecha = new Date(valor);
  if (Number.isNaN(fecha.getTime())) {
    return valor;
  }
  return new Intl.DateTimeFormat('es-CO', {
    year: 'numeric',
    month: 'short',
    day: '2-digit',
  }).format(fecha);
}

/** Formatea una marca temporal ISO incluyendo la hora. */
export function formatearFechaHora(valor: string | null | undefined): string {
  if (!valor) {
    return '—';
  }
  const fecha = new Date(valor);
  if (Number.isNaN(fecha.getTime())) {
    return valor;
  }
  return new Intl.DateTimeFormat('es-CO', {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(fecha);
}

export const etiquetaEstadoBien: Record<EstadoBien, string> = {
  ACTIVO: 'Activo',
  EN_TRASLADO: 'En traslado',
  TRASLADADO: 'Trasladado',
  REINTEGRADO: 'Reintegrado',
  DADO_DE_BAJA: 'Dado de baja',
};

export const etiquetaEstadoTraslado: Record<EstadoTraslado, string> = {
  BORRADOR: 'Borrador',
  ENVIADO: 'Enviado',
  COMPLETADO: 'Completado',
  ANULADO: 'Anulado',
};

export const etiquetaEstadoReclamacion: Record<EstadoReclamacion, string> = {
  PENDIENTE: 'Pendiente',
  ATENDIDA: 'Atendida',
  RECHAZADA: 'Rechazada',
};

export const etiquetaEstadoReintegro: Record<EstadoReintegro, string> = {
  PENDIENTE_TICKET: 'Pendiente de ticket',
  REINTEGRADO: 'Reintegrado',
  ANULADO: 'Anulado',
};

/** Devuelve un texto con valor o un guion si está vacío. */
export function oGuion(valor: string | null | undefined): string {
  return valor && valor.trim().length > 0 ? valor : '—';
}
