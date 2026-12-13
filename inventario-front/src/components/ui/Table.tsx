import type { ReactNode } from 'react';

export interface Column<T> {
  header: string;
  /** Render del valor de la celda. */
  cell: (row: T) => ReactNode;
  /** Clases adicionales para la columna (alineación, ancho). */
  className?: string;
}

interface TableProps<T> {
  columns: Column<T>[];
  rows: T[];
  keyFor: (row: T, index: number) => string | number;
  emptyMessage?: string;
}

export function Table<T>({
  columns,
  rows,
  keyFor,
  emptyMessage = 'Sin registros para mostrar.',
}: TableProps<T>) {
  return (
    <div className="overflow-x-auto rounded-lg border border-ink-200">
      <table className="min-w-full divide-y divide-ink-100 text-base">
        <thead className="bg-udea-50">
          <tr>
            {columns.map((col, i) => (
              <th
                key={i}
                scope="col"
                className={`px-5 py-3.5 text-left font-semibold text-udea-800 ${col.className ?? ''}`}
              >
                {col.header}
              </th>
            ))}
          </tr>
        </thead>
        <tbody className="divide-y divide-ink-100 bg-white">
          {rows.length === 0 ? (
            <tr>
              <td
                colSpan={columns.length}
                className="px-5 py-10 text-center text-ink-500"
              >
                {emptyMessage}
              </td>
            </tr>
          ) : (
            rows.map((row, index) => (
              <tr key={keyFor(row, index)} className="hover:bg-udea-50/40">
                {columns.map((col, i) => (
                  <td
                    key={i}
                    className={`px-5 py-3.5 text-ink-700 ${col.className ?? ''}`}
                  >
                    {col.cell(row)}
                  </td>
                ))}
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
}
