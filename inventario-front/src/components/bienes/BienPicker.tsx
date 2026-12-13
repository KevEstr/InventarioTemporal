import { useMemo, useState } from 'react';
import type { Bien } from '../../types';
import { EmptyState, Spinner } from '../ui/States';
import { oGuion } from '../../utils/format';

interface BienPickerProps {
  bienes: Bien[];
  cargando: boolean;
  /** Códigos de activo seleccionados. */
  seleccion: Set<string>;
  onToggle: (codigoActivo: string) => void;
  /** Mensaje cuando aún no se ha elegido un responsable. */
  sinResponsableMsg?: string;
  responsableElegido: boolean;
  vacioMsg?: string;
  altura?: string;
}

/**
 * Lista buscable de bienes con selección por casilla. Reutilizada en traslados,
 * reintegros y revisión de inventario para mantener una experiencia consistente.
 */
export function BienPicker({
  bienes,
  cargando,
  seleccion,
  onToggle,
  sinResponsableMsg = 'Seleccione un responsable para ver sus bienes.',
  responsableElegido,
  vacioMsg = 'Este responsable no tiene bienes disponibles.',
  altura = 'max-h-[28rem]',
}: BienPickerProps) {
  const [filtro, setFiltro] = useState('');

  const filtrados = useMemo(() => {
    const q = filtro.trim().toLowerCase();
    if (!q) {
      return bienes;
    }
    return bienes.filter(
      (b) =>
        b.codigoActivo.toLowerCase().includes(q) ||
        (b.numeroInventario ?? '').toLowerCase().includes(q) ||
        (b.descripcion ?? '').toLowerCase().includes(q),
    );
  }, [bienes, filtro]);

  if (!responsableElegido) {
    return (
      <p className="rounded-lg border border-dashed border-ink-200 bg-ink-50 px-4 py-10 text-center text-base text-ink-500">
        {sinResponsableMsg}
      </p>
    );
  }

  if (cargando) {
    return <Spinner />;
  }

  if (bienes.length === 0) {
    return <EmptyState title={vacioMsg} />;
  }

  return (
    <div>
      <input
        type="search"
        value={filtro}
        onChange={(e) => setFiltro(e.target.value)}
        placeholder="Buscar por código, inventario o descripción…"
        className="mb-3 w-full rounded-lg border border-ink-200 px-4 py-2.5 text-base focus:border-udea-500 focus:outline-none"
      />
      <div className={`${altura} space-y-2 overflow-y-auto pr-1`}>
        {filtrados.map((bien) => {
          const checked = seleccion.has(bien.codigoActivo);
          return (
            <label
              key={bien.id}
              className={`flex cursor-pointer items-start gap-3 rounded-lg border px-4 py-3 transition-colors ${
                checked
                  ? 'border-udea-400 bg-udea-50'
                  : 'border-ink-200 bg-white hover:bg-ink-50'
              }`}
            >
              <input
                type="checkbox"
                className="mt-1 h-5 w-5 accent-udea-600"
                checked={checked}
                onChange={() => onToggle(bien.codigoActivo)}
              />
              <span className="min-w-0 flex-1">
                <span className="block truncate text-base font-semibold text-ink-900">
                  {oGuion(bien.descripcion)}
                </span>
                <span className="block text-sm text-ink-500">
                  Código activo: <span className="font-mono">{bien.codigoActivo}</span> · Inventario: <span className="font-mono">{oGuion(bien.numeroInventario)}</span>
                </span>
              </span>
            </label>
          );
        })}
        {filtrados.length === 0 && (
          <p className="px-1 py-3 text-base text-ink-500">
            Ningún bien coincide con la búsqueda.
          </p>
        )}
      </div>
    </div>
  );
}
