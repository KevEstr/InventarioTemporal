import type { ReactNode } from 'react';

/** Indicador de carga centrado. */
export function Spinner({ label = 'Cargando…' }: { label?: string }) {
  return (
    <div className="flex items-center justify-center gap-3 py-14 text-ink-500">
      <span
        aria-hidden="true"
        className="h-6 w-6 animate-spin rounded-full border-[3px] border-udea-500 border-t-transparent"
      />
      <span className="text-base">{label}</span>
    </div>
  );
}

interface EmptyStateProps {
  title: string;
  description?: string;
  action?: ReactNode;
}

/** Estado vacío con mensaje y acción opcional. */
export function EmptyState({ title, description, action }: EmptyStateProps) {
  return (
    <div className="flex flex-col items-center justify-center gap-3 rounded-lg border border-dashed border-ink-200 bg-ink-50 px-6 py-14 text-center">
      <p className="text-lg font-semibold text-ink-700">{title}</p>
      {description && <p className="max-w-md text-base text-ink-500">{description}</p>}
      {action && <div className="mt-2">{action}</div>}
    </div>
  );
}

/** Bloque de error con mensaje y reintento opcional. */
export function ErrorState({
  message,
  onRetry,
}: {
  message: string;
  onRetry?: () => void;
}) {
  return (
    <div className="rounded-lg border border-red-200 bg-red-50 px-5 py-4 text-base text-red-700">
      <p>{message}</p>
      {onRetry && (
        <button
          onClick={onRetry}
          className="mt-2 font-semibold underline underline-offset-2 hover:text-red-800"
        >
          Reintentar
        </button>
      )}
    </div>
  );
}
