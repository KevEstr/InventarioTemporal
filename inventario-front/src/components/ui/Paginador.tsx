interface Props {
  paginaActual: number;
  totalPaginas: number;
  total: number;
  tamano: number;
  onIr: (n: number) => void;
  loading?: boolean;
}

/**
 * Controles de paginación reutilizables.
 * Muestra: « Anterior  1 2 3 … N  Siguiente » + resumen de registros.
 */
export function Paginador({ paginaActual, totalPaginas, total, tamano, onIr, loading }: Props) {
  if (totalPaginas <= 1) return null;

  const desde = paginaActual * tamano + 1;
  const hasta = Math.min((paginaActual + 1) * tamano, total);

  // Generar páginas visibles: siempre primera, última, actual y sus vecinas
  const paginas = generarPaginas(paginaActual, totalPaginas);

  return (
    <div className="mt-4 flex flex-col items-center gap-3 sm:flex-row sm:items-center sm:justify-between">
      {/* Resumen */}
      <p className="text-sm text-ink-500 order-2 sm:order-1">
        Mostrando <span className="font-medium text-ink-700">{desde}–{hasta}</span> de{' '}
        <span className="font-medium text-ink-700">{total}</span>
      </p>

      {/* Botones */}
      <div className="flex items-center gap-1 order-1 sm:order-2">
        <NavBtn
          onClick={() => onIr(paginaActual - 1)}
          disabled={paginaActual === 0 || Boolean(loading)}
          label="Anterior"
        >
          <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
            <path strokeLinecap="round" strokeLinejoin="round" d="M15.75 19.5L8.25 12l7.5-7.5" />
          </svg>
        </NavBtn>

        {paginas.map((p, i) =>
          p === '...' ? (
            <span key={`e${i}`} className="px-2 text-sm text-ink-400">…</span>
          ) : (
            <button
              key={p}
              onClick={() => onIr(p as number)}
              disabled={loading}
              className={`min-w-[2rem] rounded-lg px-2.5 py-1.5 text-sm font-medium transition-colors ${
                p === paginaActual
                  ? 'bg-udea-600 text-white'
                  : 'border border-ink-200 text-ink-700 hover:bg-ink-50 disabled:opacity-50'
              }`}
            >
              {(p as number) + 1}
            </button>
          )
        )}

        <NavBtn
          onClick={() => onIr(paginaActual + 1)}
          disabled={paginaActual >= totalPaginas - 1 || Boolean(loading)}
          label="Siguiente"
        >
          <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
            <path strokeLinecap="round" strokeLinejoin="round" d="M8.25 4.5l7.5 7.5-7.5 7.5" />
          </svg>
        </NavBtn>
      </div>
    </div>
  );
}

function NavBtn({
  onClick, disabled, label, children,
}: {
  onClick: () => void;
  disabled: boolean;
  label: string;
  children: React.ReactNode;
}) {
  return (
    <button
      onClick={onClick}
      disabled={disabled}
      aria-label={label}
      className="flex h-8 w-8 items-center justify-center rounded-lg border border-ink-200 text-ink-600 hover:bg-ink-50 disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
    >
      {children}
    </button>
  );
}

/** Genera la secuencia de páginas a mostrar con elipsis. */
function generarPaginas(actual: number, total: number): (number | '...')[] {
  if (total <= 7) {
    return Array.from({ length: total }, (_, i) => i);
  }
  const paginas: (number | '...')[] = [];
  const agregar = (n: number) => {
    if (!paginas.includes(n)) paginas.push(n);
  };

  agregar(0);
  if (actual > 2) paginas.push('...');
  for (let i = Math.max(1, actual - 1); i <= Math.min(total - 2, actual + 1); i++) {
    agregar(i);
  }
  if (actual < total - 3) paginas.push('...');
  agregar(total - 1);

  return paginas;
}
