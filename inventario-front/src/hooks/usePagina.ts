import { useCallback, useEffect, useState } from 'react';
import type { Pagina } from '../types';

interface UsePaginaResult<T> {
  pagina: Pagina<T> | null;
  loading: boolean;
  error: string | null;
  paginaActual: number;
  irA: (n: number) => void;
  recargar: () => void;
}

/**
 * Hook para manejar listados paginados del backend.
 * @param fetcher  función que recibe el número de página y devuelve la página
 * @param tamano   número de registros por página (def 10)
 * @param deps     dependencias adicionales que fuerzan recarga (como [reloadKey])
 */
export function usePagina<T>(
  fetcher: (page: number, size: number) => Promise<Pagina<T>>,
  tamano = 10,
  deps: unknown[] = [],
): UsePaginaResult<T> {
  const [paginaActual, setPaginaActual] = useState(0);
  const [pagina, setPagina] = useState<Pagina<T> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [tick, setTick] = useState(0);

  const recargar = useCallback(() => {
    setPaginaActual(0);
    setTick((t) => t + 1);
  }, []);

  useEffect(() => {
    let cancelado = false;
    setLoading(true);
    setError(null);
    fetcher(paginaActual, tamano)
      .then((data) => { if (!cancelado) { setPagina(data); setLoading(false); } })
      .catch((err) => {
        if (!cancelado) {
          setError(err?.response?.data?.message ?? err?.message ?? 'Error al cargar datos');
          setLoading(false);
        }
      });
    return () => { cancelado = true; };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [paginaActual, tamano, tick, ...deps]);

  const irA = useCallback((n: number) => {
    setPaginaActual(n);
  }, []);

  return { pagina, loading, error, paginaActual, irA, recargar };
}
