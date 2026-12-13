import { useEffect, useId, useRef, useState } from 'react';
import { FieldWrapper } from './Field';

export interface SearchableOption {
  value: string;
  label: string;
  sublabel?: string;
}

interface Props {
  label: string;
  required?: boolean;
  hint?: string;
  placeholder?: string;
  options: SearchableOption[];
  value: string;
  onChange: (value: string) => void;
  disabled?: boolean;
}

/**
 * Select con búsqueda integrada. Muestra un input que filtra las opciones
 * en tiempo real. Accesible con teclado (ArrowUp/Down, Enter, Escape).
 */
export function SearchableSelect({
  label,
  required,
  hint,
  placeholder = 'Seleccione…',
  options,
  value,
  onChange,
  disabled,
}: Props) {
  const id = useId();
  const containerRef = useRef<HTMLDivElement>(null);
  const inputRef = useRef<HTMLInputElement>(null);
  const listRef = useRef<HTMLUListElement>(null);

  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState('');
  const [highlighted, setHighlighted] = useState<number>(-1);

  const selected = options.find((o) => o.value === value) ?? null;

  const filtered = query.trim()
    ? options.filter(
        (o) =>
          o.label.toLowerCase().includes(query.toLowerCase()) ||
          (o.sublabel?.toLowerCase().includes(query.toLowerCase()) ?? false),
      )
    : options;

  // Cierra el dropdown al hacer clic fuera
  useEffect(() => {
    const handler = (e: MouseEvent) => {
      if (containerRef.current && !containerRef.current.contains(e.target as Node)) {
        setOpen(false);
        setQuery('');
      }
    };
    document.addEventListener('mousedown', handler);
    return () => document.removeEventListener('mousedown', handler);
  }, []);

  // Cuando abre, enfoca el input de búsqueda
  useEffect(() => {
    if (open) {
      setHighlighted(-1);
      setTimeout(() => inputRef.current?.focus(), 10);
    }
  }, [open]);

  // Scroll al ítem resaltado
  useEffect(() => {
    if (highlighted >= 0 && listRef.current) {
      const item = listRef.current.children[highlighted] as HTMLElement;
      item?.scrollIntoView({ block: 'nearest' });
    }
  }, [highlighted]);

  const selectOption = (opt: SearchableOption) => {
    onChange(opt.value);
    setOpen(false);
    setQuery('');
  };

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (!open) {
      if (e.key === 'Enter' || e.key === ' ' || e.key === 'ArrowDown') {
        e.preventDefault();
        setOpen(true);
      }
      return;
    }
    if (e.key === 'Escape') {
      setOpen(false);
      setQuery('');
      return;
    }
    if (e.key === 'ArrowDown') {
      e.preventDefault();
      setHighlighted((h) => Math.min(h + 1, filtered.length - 1));
    } else if (e.key === 'ArrowUp') {
      e.preventDefault();
      setHighlighted((h) => Math.max(h - 1, 0));
    } else if (e.key === 'Enter') {
      e.preventDefault();
      if (highlighted >= 0 && filtered[highlighted]) {
        selectOption(filtered[highlighted]);
      }
    }
  };

  const controlBase =
    'w-full rounded-lg border bg-white px-4 py-2.5 text-base text-left transition-colors focus:outline-none disabled:bg-ink-50 disabled:text-ink-400';

  return (
    <FieldWrapper label={label} htmlFor={id} hint={hint} required={required}>
      <div ref={containerRef} className="relative" onKeyDown={handleKeyDown}>
        {/* Trigger */}
        <button
          id={id}
          type="button"
          disabled={disabled}
          aria-haspopup="listbox"
          aria-expanded={open}
          onClick={() => !disabled && setOpen((v) => !v)}
          className={`${controlBase} flex items-center justify-between gap-2 ${
            open
              ? 'border-udea-500 ring-1 ring-udea-500'
              : 'border-ink-200 hover:border-ink-300'
          }`}
        >
          <span className={selected ? 'text-ink-900' : 'text-ink-400'}>
            {selected ? selected.label : placeholder}
          </span>
          <svg
            xmlns="http://www.w3.org/2000/svg"
            className={`h-4 w-4 shrink-0 text-ink-400 transition-transform ${open ? 'rotate-180' : ''}`}
            fill="none"
            viewBox="0 0 24 24"
            stroke="currentColor"
            strokeWidth={2}
          >
            <path strokeLinecap="round" strokeLinejoin="round" d="m19.5 8.25-7.5 7.5-7.5-7.5" />
          </svg>
        </button>

        {/* Dropdown */}
        {open && (
          <div className="absolute z-50 mt-1 w-full overflow-hidden rounded-xl border border-ink-200 bg-white shadow-lg">
            {/* Search input */}
            <div className="border-b border-ink-100 px-3 py-2.5">
              <div className="flex items-center gap-2 rounded-lg border border-ink-200 bg-ink-50 px-3 py-1.5">
                <svg
                  xmlns="http://www.w3.org/2000/svg"
                  className="h-4 w-4 shrink-0 text-ink-400"
                  fill="none"
                  viewBox="0 0 24 24"
                  stroke="currentColor"
                  strokeWidth={2}
                >
                  <path strokeLinecap="round" strokeLinejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z" />
                </svg>
                <input
                  ref={inputRef}
                  type="text"
                  value={query}
                  onChange={(e) => { setQuery(e.target.value); setHighlighted(0); }}
                  placeholder="Buscar…"
                  className="w-full bg-transparent text-sm text-ink-900 placeholder:text-ink-400 focus:outline-none"
                />
                {query && (
                  <button
                    type="button"
                    onClick={() => { setQuery(''); setHighlighted(-1); inputRef.current?.focus(); }}
                    className="shrink-0 text-ink-400 hover:text-ink-600"
                  >
                    <svg xmlns="http://www.w3.org/2000/svg" className="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2.5}>
                      <path strokeLinecap="round" strokeLinejoin="round" d="M6 18 18 6M6 6l12 12" />
                    </svg>
                  </button>
                )}
              </div>
            </div>

            {/* Options list */}
            <ul
              ref={listRef}
              role="listbox"
              className="max-h-56 overflow-y-auto py-1"
            >
              {filtered.length === 0 ? (
                <li className="px-4 py-3 text-sm text-ink-400 text-center">
                  Sin resultados
                </li>
              ) : (
                filtered.map((opt, i) => {
                  const isSelected = opt.value === value;
                  const isHighlighted = i === highlighted;
                  return (
                    <li
                      key={opt.value}
                      role="option"
                      aria-selected={isSelected}
                      onMouseEnter={() => setHighlighted(i)}
                      onMouseDown={(e) => { e.preventDefault(); selectOption(opt); }}
                      className={`cursor-pointer px-4 py-3 text-base transition-colors ${
                        isHighlighted
                          ? 'bg-udea-50 text-udea-800'
                          : isSelected
                          ? 'bg-udea-50/60 text-udea-700'
                          : 'text-ink-800 hover:bg-ink-50'
                      }`}
                    >
                      <span className="font-medium">{opt.label}</span>
                      {isSelected && (
                        <svg xmlns="http://www.w3.org/2000/svg" className="ml-1 inline h-3.5 w-3.5 text-udea-600" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2.5}>
                          <path strokeLinecap="round" strokeLinejoin="round" d="m4.5 12.75 6 6 9-13.5" />
                        </svg>
                      )}
                    </li>
                  );
                })
              )}
            </ul>
          </div>
        )}
      </div>
    </FieldWrapper>
  );
}
