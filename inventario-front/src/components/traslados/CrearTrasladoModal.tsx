import { useEffect, useMemo, useState } from 'react';
import { Modal } from '../ui/Modal';
import { Button } from '../ui/Button';
import { TextField } from '../ui/Field';
import { SearchableSelect } from '../ui/SearchableSelect';
import { Spinner } from '../ui/States';
import { BienPicker } from '../bienes/BienPicker';
import { useToast } from '../ui/toast';
import { useAuth } from '../../auth/AuthContext';
import { useAsync } from '../../hooks/useAsync';
import { responsableService } from '../../services/responsableService';
import { inventarioService } from '../../services/inventarioService';
import { trasladoService } from '../../services/trasladoService';
import { getErrorMessage } from '../../services/api';
import type { Bien } from '../../types';

interface Props {
  onClose: () => void;
  onCreado: () => void;
}

export function CrearTrasladoModal({ onClose, onCreado }: Props) {
  const toast = useToast();
  const { usuario } = useAuth();
  const responsables = useAsync(() => responsableService.listar(), []);
  const misBienes = useAsync(() => inventarioService.misBienes(), []);

  const [modoManual, setModoManual] = useState(false);
  const [responsableDestinoId, setResponsableDestinoId] = useState('');
  const [numero, setNumero] = useState('');
  const [correoDestino, setCorreoDestino] = useState('');
  const [seleccion, setSeleccion] = useState<Set<string>>(new Set());
  const [guardando, setGuardando] = useState(false);

  // Campos manuales
  const [manNombre, setManNombre] = useState('');
  const [manCedula, setManCedula] = useState('');
  const [manCorreo, setManCorreo] = useState('');
  const [manFacultad, setManFacultad] = useState('');
  const [manDepartamento, setManDepartamento] = useState('');
  const [manUbicacion, setManUbicacion] = useState('');
  const [manCentroCosto, _setManCentroCosto] = useState('');

  const bienesActivos: Bien[] = useMemo(
    () => (misBienes.data ?? []).filter((b) => b.estado === 'ACTIVO'),
    [misBienes.data],
  );

  const destinoSeleccionado = useMemo(
    () =>
      responsables.data?.find((r) => String(r.id) === responsableDestinoId) ?? null,
    [responsables.data, responsableDestinoId],
  );

  useEffect(() => {
    if (!modoManual) {
      setCorreoDestino(destinoSeleccionado?.correo ?? '');
    }
  }, [destinoSeleccionado, modoManual]);

  const toggle = (codigoActivo: string) => {
    setSeleccion((prev) => {
      const next = new Set(prev);
      if (next.has(codigoActivo)) next.delete(codigoActivo);
      else next.add(codigoActivo);
      return next;
    });
  };

  const crear = async () => {
    if (!modoManual && !responsableDestinoId) {
      toast.error('Seleccione el responsable de destino.');
      return;
    }
    if (modoManual && !manNombre.trim()) {
      toast.error('Ingrese el nombre del responsable destino.');
      return;
    }
    if (seleccion.size === 0) {
      toast.error('Seleccione al menos un bien para trasladar.');
      return;
    }
    setGuardando(true);
    try {
      await trasladoService.crear({
        numero: numero.trim() || null,
        responsableDestinoId: modoManual ? null : Number(responsableDestinoId),
        correoDestino: modoManual ? manCorreo.trim() || null : correoDestino.trim() || null,
        destinoManual: modoManual
          ? {
              nombre: manNombre.trim(),
              cedula: manCedula.trim() || null,
              correo: manCorreo.trim() || null,
              facultad: manFacultad.trim() || null,
              departamento: manDepartamento.trim() || null,
              ubicacion: manUbicacion.trim() || null,
              centroCosto: manCentroCosto.trim() || null,
            }
          : null,
        numerosInventario: Array.from(seleccion), // son códigos de activo
      });
      toast.success('Solicitud de traslado creada.');
      onCreado();
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setGuardando(false);
    }
  };

  const destinos = (responsables.data ?? []).filter(
    (r) => r.id !== usuario?.responsableId,
  );

  return (
    <Modal
      open
      title="Nueva solicitud de traslado"
      onClose={onClose}
      size="lg"
      footer={
        <>
          <Button variant="outline" onClick={onClose} disabled={guardando}>
            Cancelar
          </Button>
          <Button onClick={crear} loading={guardando}>
            Crear traslado ({seleccion.size})
          </Button>
        </>
      }
    >
      {responsables.loading || misBienes.loading ? (
        <Spinner />
      ) : (
        <div className="space-y-5">
          {/* Toggle modo */}
          <div className="flex items-center gap-3">
            <button
              type="button"
              onClick={() => setModoManual(false)}
              className={`rounded-lg px-4 py-2 text-sm font-medium transition-colors ${
                !modoManual
                  ? 'bg-udea-600 text-white'
                  : 'bg-ink-100 text-ink-600 hover:bg-ink-200'
              }`}
            >
              Responsable registrado
            </button>
            <button
              type="button"
              onClick={() => setModoManual(true)}
              className={`rounded-lg px-4 py-2 text-sm font-medium transition-colors ${
                modoManual
                  ? 'bg-udea-600 text-white'
                  : 'bg-ink-100 text-ink-600 hover:bg-ink-200'
              }`}
            >
              Persona no registrada
            </button>
          </div>

          {!modoManual ? (
            /* Modo selector de responsable existente */
            <div className="grid gap-4 sm:grid-cols-2">
              <SearchableSelect
                label="Responsable destino (recibe)"
                required
                placeholder="Seleccione…"
                value={responsableDestinoId}
                onChange={setResponsableDestinoId}
                options={destinos.map((r) => ({
                  value: String(r.id),
                  label: r.nombre,
                  sublabel: r.cedula ?? undefined,
                }))}
              />

              <TextField
                label="Número de traslado"
                name="numero"
                value={numero}
                onChange={(e) => setNumero(e.target.value)}
                placeholder="Opcional"
              />

              <TextField
                label="Correo del destino"
                name="correoDestino"
                type="email"
                value={correoDestino}
                onChange={(e) => setCorreoDestino(e.target.value)}
                hint="Necesario para enviar el documento por correo."
                placeholder="nombre@udea.edu.co"
              />
            </div>
          ) : (
            /* Modo datos manuales */
            <div className="space-y-4">
              <p className="text-sm text-ink-500">
                Ingrese los datos de la persona que recibirá el traslado. Si luego se registra con el mismo correo, el sistema vinculará automáticamente este traslado a su cuenta.
              </p>
              <div className="grid gap-4 sm:grid-cols-2">
                <TextField
                  label="Nombre completo"
                  name="manNombre"
                  required
                  value={manNombre}
                  onChange={(e) => setManNombre(e.target.value)}
                  placeholder="Juan Pérez"
                />
                <TextField
                  label="Cédula"
                  name="manCedula"
                  value={manCedula}
                  onChange={(e) => setManCedula(e.target.value)}
                  placeholder="1234567890"
                />
                <TextField
                  label="Correo"
                  name="manCorreo"
                  type="email"
                  value={manCorreo}
                  onChange={(e) => setManCorreo(e.target.value)}
                  placeholder="correo@udea.edu.co"
                  hint="Importante: se usará para vincular cuando se registre."
                />
                <TextField
                  label="Facultad"
                  name="manFacultad"
                  value={manFacultad}
                  onChange={(e) => setManFacultad(e.target.value)}
                  placeholder="Opcional"
                />
                <TextField
                  label="Departamento"
                  name="manDepartamento"
                  value={manDepartamento}
                  onChange={(e) => setManDepartamento(e.target.value)}
                  placeholder="Opcional"
                />
                <TextField
                  label="Ubicación"
                  name="manUbicacion"
                  value={manUbicacion}
                  onChange={(e) => setManUbicacion(e.target.value)}
                  placeholder="Opcional"
                />
              </div>
            </div>
          )}

          <div>
            <h3 className="mb-2 text-base font-semibold text-ink-700">
              Mis bienes a trasladar{' '}
              {seleccion.size > 0 && (
                <span className="font-normal text-ink-500">
                  ({seleccion.size} seleccionados)
                </span>
              )}
            </h3>
            <BienPicker
              bienes={bienesActivos}
              cargando={false}
              seleccion={seleccion}
              onToggle={toggle}
              responsableElegido
              vacioMsg="No tiene bienes activos para trasladar."
              altura="max-h-80"
            />
          </div>
        </div>
      )}
    </Modal>
  );
}
