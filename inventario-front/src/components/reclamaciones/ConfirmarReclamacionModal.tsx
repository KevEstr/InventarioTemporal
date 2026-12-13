import { Modal } from '../ui/Modal';
import { Button } from '../ui/Button';
import type { Bien } from '../../types';
import { oGuion } from '../../utils/format';

interface Props {
  bien: Bien;
  enviando: boolean;
  onConfirmar: () => void;
  onClose: () => void;
}

/**
 * Confirmación previa al envío de una reclamación, explicando qué significa reportar
 * que se tiene un bien a nombre de otra persona.
 */
export function ConfirmarReclamacionModal({
  bien,
  enviando,
  onConfirmar,
  onClose,
}: Props) {
  return (
    <Modal
      open
      title="Reportar que tiene este bien"
      onClose={onClose}
      headerDark
      footer={
        <>
          <Button variant="outline" onClick={onClose} disabled={enviando}>
            Cancelar
          </Button>
          <Button onClick={onConfirmar} loading={enviando}>
            Sí, reportar
          </Button>
        </>
      }
    >
      <div className="space-y-5">
        <p className="text-base text-ink-600">
          Va a informar a{' '}
          <span className="font-semibold text-ink-900">
            {oGuion(bien.responsableActualNombre)}
          </span>{' '}
          que usted tiene en su poder el siguiente bien que figura a su nombre:
        </p>

        <div className="rounded-lg border border-ink-200 bg-ink-50 px-4 py-3">
          <p className="text-base font-semibold text-ink-900">
            {oGuion(bien.descripcion)}
          </p>
          <p className="mt-1 text-sm text-ink-500">
            <span className="font-mono">{bien.codigoActivo}</span> · Inv.{' '}
            {oGuion(bien.numeroInventario)}
          </p>
        </div>

        <div className="pt-2">
          <p className="mb-2 text-base font-semibold text-ink-800">
            Al confirmar:
          </p>
          <ul className="list-disc space-y-2 pl-5 text-base text-ink-600">
            <li>Se notificará al responsable actual que usted tiene este bien en su poder.</li>
            <li>El responsable revisará la solicitud y generará el traslado formal.</li>
          </ul>
        </div>
      </div>
    </Modal>
  );
}
