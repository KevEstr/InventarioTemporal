import { Modal } from '../ui/Modal';
import type { Reintegro } from '../../types';
import { formatearFecha, oGuion } from '../../utils/format';

interface Props {
  reintegro: Reintegro;
  onClose: () => void;
}

/** Modal que muestra todos los bienes de un reintegro con sus datos separados. */
export function DetalleReintegroModal({ reintegro, onClose }: Props) {
  return (
    <Modal
      open
      title={`Reintegro — ${formatearFecha(reintegro.fechaSolicitud)}`}
      onClose={onClose}
      size="lg"
    >
      <div className="space-y-6">
        {reintegro.numeroTicket && (
          <div>
            <p className="text-xs font-semibold uppercase tracking-wide text-ink-400">
              Ticket
            </p>
            <p className="mt-1 text-base font-semibold text-udea-700">
              {reintegro.numeroTicket}
            </p>
          </div>
        )}

        <p className="text-sm font-semibold uppercase tracking-wide text-ink-400">
          Bienes ({reintegro.items.length})
        </p>

        <div className="space-y-4">
          {reintegro.items.map((item, i) => (
            <div
              key={i}
              className="rounded-lg border border-ink-200 bg-ink-50 px-5 py-4"
            >
              <div className="flex items-center gap-3 mb-3">
                <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-udea-100">
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4 text-udea-600" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.6}>
                    <path strokeLinecap="round" strokeLinejoin="round" d="M20.25 7.5l-.625 10.632a2.25 2.25 0 01-2.247 2.118H6.622a2.25 2.25 0 01-2.247-2.118L3.75 7.5M10 11.25h4M3.375 7.5h17.25c.621 0 1.125-.504 1.125-1.125v-1.5c0-.621-.504-1.125-1.125-1.125H3.375c-.621 0-1.125.504-1.125 1.125v1.5c0 .621.504 1.125 1.125 1.125z" />
                  </svg>
                </div>
                <p className="text-base font-medium text-ink-900">
                  {oGuion(item.descripcion)}
                </p>
              </div>

              <dl className="grid grid-cols-2 gap-x-6 gap-y-3">
                <div>
                  <dt className="text-xs font-semibold uppercase tracking-wide text-ink-400">
                    Número de inventario
                  </dt>
                  <dd className="mt-0.5 text-base font-semibold text-ink-800">
                    {oGuion(item.numeroInventario)}
                  </dd>
                </div>
                <div>
                  <dt className="text-xs font-semibold uppercase tracking-wide text-ink-400">
                    Código del activo
                  </dt>
                  <dd className="mt-0.5 font-mono text-base text-ink-800">
                    {item.codigoActivo}
                  </dd>
                </div>
                {item.serial && (
                  <div>
                    <dt className="text-xs font-semibold uppercase tracking-wide text-ink-400">
                      Serial
                    </dt>
                    <dd className="mt-0.5 text-base text-ink-800">{item.serial}</dd>
                  </div>
                )}
              </dl>
            </div>
          ))}
        </div>
      </div>
    </Modal>
  );
}
