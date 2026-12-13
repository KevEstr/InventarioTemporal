import { useEffect, type ReactNode } from 'react';

interface ModalProps {
  open: boolean;
  title: string;
  onClose: () => void;
  children: ReactNode;
  footer?: ReactNode;
  size?: 'md' | 'lg';
  /** Cabecera con fondo verde oscuro institucional. */
  headerDark?: boolean;
}

export function Modal({
  open,
  title,
  onClose,
  children,
  footer,
  size = 'md',
  headerDark = false,
}: ModalProps) {
  useEffect(() => {
    if (!open) {
      return;
    }
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        onClose();
      }
    };
    document.addEventListener('keydown', onKey);
    return () => document.removeEventListener('keydown', onKey);
  }, [open, onClose]);

  if (!open) {
    return null;
  }

  const maxWidth = size === 'lg' ? 'max-w-3xl' : 'max-w-xl';

  return (
    <div
      className="fixed inset-0 z-40 flex items-center justify-center overflow-y-auto bg-ink-900/50 p-4 sm:p-8"
      role="dialog"
      aria-modal="true"
      aria-label={title}
      onMouseDown={(e) => {
        if (e.target === e.currentTarget) {
          onClose();
        }
      }}
    >
      <div
        className={`flex w-full ${maxWidth} max-h-[90vh] flex-col overflow-hidden rounded-xl border border-ink-200 bg-white shadow-xl`}
      >
        <header
          className={`flex shrink-0 items-center justify-between px-7 py-5 ${
            headerDark
              ? 'bg-udea-800 text-white'
              : 'border-b border-ink-100 text-ink-900'
          }`}
        >
          <h2 className="text-xl font-semibold">{title}</h2>
          <button
            onClick={onClose}
            className={`text-2xl leading-none ${
              headerDark ? 'text-white/70 hover:text-white' : 'text-ink-400 hover:text-ink-700'
            }`}
            aria-label="Cerrar"
          >
            ×
          </button>
        </header>
        <div className="overflow-y-auto px-7 py-6">{children}</div>
        {footer && (
          <footer className="flex shrink-0 justify-end gap-3 border-t border-ink-100 bg-ink-50 px-7 py-5">
            {footer}
          </footer>
        )}
      </div>
    </div>
  );
}
