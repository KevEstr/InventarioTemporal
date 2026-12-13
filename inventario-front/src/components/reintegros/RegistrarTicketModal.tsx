import { useState } from 'react';
import { Modal } from '../ui/Modal';
import { Button } from '../ui/Button';
import { TextField } from '../ui/Field';
import { useToast } from '../ui/toast';
import { reintegroService } from '../../services/reintegroService';
import { getErrorMessage } from '../../services/api';
import type { Reintegro } from '../../types';

interface Props {
  reintegro: Reintegro;
  onClose: () => void;
  onRegistrado: () => void;
}

export function RegistrarTicketModal({ reintegro, onClose, onRegistrado }: Props) {
  const toast = useToast();
  const [ticket, setTicket] = useState('');
  const [guardando, setGuardando] = useState(false);

  const registrar = async () => {
    if (!ticket.trim()) {
      toast.error('Ingrese el número de ticket.');
      return;
    }
    setGuardando(true);
    try {
      await reintegroService.registrarTicket(reintegro.id, ticket.trim());
      toast.success('Reintegro formalizado con su número de ticket.');
      onRegistrado();
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setGuardando(false);
    }
  };

  return (
    <Modal
      open
      title="Registrar número de ticket"
      onClose={onClose}
      footer={
        <>
          <Button variant="outline" onClick={onClose} disabled={guardando}>
            Cancelar
          </Button>
          <Button onClick={registrar} loading={guardando}>
            Formalizar reintegro
          </Button>
        </>
      }
    >
      <div className="space-y-4">
        <p className="text-base text-ink-600">
          Radique la solicitud en{' '}
          <span className="font-semibold text-udea-700">soluciones.udea.edu.co</span> y
          registre aquí el número de ticket para formalizar el reintegro de{' '}
          <span className="font-semibold">{reintegro.items.length}</span> bien(es).
        </p>
        <TextField
          label="Número de ticket"
          name="ticket"
          required
          value={ticket}
          onChange={(e) => setTicket(e.target.value)}
          placeholder="Ej. SOL-2026-12345"
        />
      </div>
    </Modal>
  );
}
