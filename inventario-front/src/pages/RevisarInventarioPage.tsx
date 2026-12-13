import { useState, useMemo, type FormEvent } from 'react';
import { PageHeader } from '../components/layout/PageHeader';
import { Card, CardBody } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { Spinner, EmptyState } from '../components/ui/States';
import { ConfirmarAvisoReintegroModal } from '../components/reintegros/ConfirmarAvisoReintegroModal';
import { HistorialBienModal } from '../components/bienes/HistorialBienModal';
import { useToast } from '../components/ui/toast';
import { useAuth } from '../auth/AuthContext';
import { inventarioService } from '../services/inventarioService';
import { reclamacionService } from '../services/reclamacionService';
import { avisoReintegroService } from '../services/avisoReintegroService';
import { getErrorMessage } from '../services/api';
import type { Bien } from '../types';
import { oGuion } from '../utils/format';

export function RevisarInventarioPage() {
  const toast = useToast();
  const { usuario } = useAuth();
  const [query, setQuery] = useState('');
  const [buscando, setBuscando] = useState(false);
  const [resultados, setResultados] = useState<Bien[] | null>(null);
  const [seleccion, setSeleccion] = useState<Set<number>>(new Set());
  const [confirmarReclamacion, setConfirmarReclamacion] = useState(false);
  const [enviando, setEnviando] = useState(false);
  const [avisoReintegro, setAvisoReintegro] = useState<Bien | null>(null);
  const [enviandoAviso, setEnviandoAviso] = useState(false);
  const [historialBienId, setHistorialBienId] = useState<number | null>(null);

  const buscar = async (e: FormEvent) => {
    e.preventDefault();
    const numero = query.trim();
    if (!numero) {
      toast.error('Ingrese un término de búsqueda.');
      return;
    }
    setBuscando(true);
    setResultados(null);
    setSeleccion(new Set());
    try {
      const data = await inventarioService.buscar(numero);
      setResultados(data);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setBuscando(false);
    }
  };

  // Bienes seleccionados
  const seleccionados = useMemo(
    () => (resultados ?? []).filter((b) => seleccion.has(b.id)),
    [resultados, seleccion],
  );

  // Todos los seleccionados deben ser del mismo responsable para poder reclamar
  const responsableComun = useMemo(() => {
    if (seleccionados.length === 0) return null;
    const ids = new Set(seleccionados.map((b) => b.responsableActualId));
    if (ids.size !== 1) return null;
    return seleccionados[0];
  }, [seleccionados]);

  const toggleSeleccion = (bien: Bien) => {
    setSeleccion((prev) => {
      const next = new Set(prev);
      if (next.has(bien.id)) {
        next.delete(bien.id);
      } else {
        next.add(bien.id);
      }
      return next;
    });
  };

  const reclamarSeleccionados = async () => {
    if (!responsableComun || !responsableComun.responsableActualId) return;
    const numeros = seleccionados
      .map((b) => b.numeroInventario)
      .filter((n): n is string => n !== null);
    if (numeros.length === 0) return;

    setEnviando(true);
    try {
      await reclamacionService.crear({
        responsableOrigenId: responsableComun.responsableActualId,
        numerosInventario: numeros,
      });
      toast.success(
        `Reclamación de ${numeros.length} bien(es) enviada a ${responsableComun.responsableActualNombre}.`,
      );
      setSeleccion(new Set());
      setConfirmarReclamacion(false);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setEnviando(false);
    }
  };

  const solicitarReintegro = async () => {
    const bien = avisoReintegro;
    if (!bien || !bien.responsableActualId || !bien.numeroInventario) return;
    setEnviandoAviso(true);
    try {
      await avisoReintegroService.crear({
        responsableDestinoId: bien.responsableActualId,
        numerosInventario: [bien.numeroInventario],
      });
      toast.success(`Aviso enviado a ${bien.responsableActualNombre}.`);
      setAvisoReintegro(null);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setEnviandoAviso(false);
    }
  };

  return (
    <div>
      <PageHeader
        title="Consultar bienes"
        description="Busque por nombre, número de inventario, serial o código activo. Si encuentra bienes que tiene en su poder, selecciónelos para notificar al responsable actual."
      />

      {/* Barra de búsqueda */}
      <form onSubmit={buscar} className="mb-8">
        <div className="flex gap-3">
          <div className="flex flex-1 items-center gap-3 rounded-xl border border-ink-300 bg-white px-5 shadow-sm">
            <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5 shrink-0 text-ink-400" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.7}>
              <path strokeLinecap="round" strokeLinejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z" />
            </svg>
            <input
              type="text"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="Buscar por nombre, número de inventario, serial o código activo…"
              className="w-full py-3.5 text-base text-ink-900 placeholder:text-ink-400 focus:outline-none"
            />
          </div>
          <Button type="submit" loading={buscando} className="px-7">
            Buscar
          </Button>
        </div>
      </form>

      {/* Resultados */}
      {buscando && <Spinner />}

      {resultados !== null && !buscando && resultados.length === 0 && (
        <Card>
          <CardBody>
            <EmptyState
              title="No se encontró ningún bien"
              description="Verifique el término de búsqueda e intente de nuevo."
            />
          </CardBody>
        </Card>
      )}

      {resultados !== null && !buscando && resultados.length > 0 && (
        <>
          <div className="space-y-4">
            {resultados.map((bien) => {
              const esMio = bien.responsableActualId === usuario?.responsableId;
              const seleccionable = !esMio && bien.estado === 'ACTIVO';
              const estaSeleccionado = seleccion.has(bien.id);
              return (
                <BienCard
                  key={bien.id}
                  bien={bien}
                  esMio={esMio}
                  nombreUsuario={`${usuario?.nombres ?? ''} ${usuario?.apellidos ?? ''}`.trim()}
                  seleccionable={seleccionable}
                  seleccionado={estaSeleccionado}
                  onToggleSeleccion={() => toggleSeleccion(bien)}
                  onSolicitarReintegro={() => setAvisoReintegro(bien)}
                  onVerHistorial={() => setHistorialBienId(bien.id)}
                  onTenedorGuardado={(actualizado) => {
                    setResultados((prev) =>
                      prev?.map((b) => (b.id === actualizado.id ? actualizado : b)) ?? null,
                    );
                  }}
                />
              );
            })}
          </div>

          {/* Barra flotante de acciones cuando hay selección */}
          {seleccion.size > 0 && (
            <div className="fixed bottom-6 left-1/2 z-30 -translate-x-1/2">
              <div className="flex items-center gap-4 rounded-xl border border-ink-200 bg-white px-6 py-4 shadow-lg">
                <span className="text-sm font-medium text-ink-700">
                  {seleccion.size} bien{seleccion.size > 1 ? 'es' : ''} seleccionado{seleccion.size > 1 ? 's' : ''}
                </span>
                {responsableComun ? (
                  <Button size="sm" onClick={() => setConfirmarReclamacion(true)}>
                    Reportar que los tengo
                  </Button>
                ) : (
                  <span className="text-sm text-ink-500">
                    Seleccione bienes del mismo responsable
                  </span>
                )}
                <Button size="sm" variant="outline" onClick={() => setSeleccion(new Set())}>
                  Cancelar
                </Button>
              </div>
            </div>
          )}
        </>
      )}

      {/* Modal de confirmación de reclamación múltiple */}
      {confirmarReclamacion && responsableComun && (
        <ConfirmarReclamacionMultipleModal
          bienes={seleccionados}
          responsableNombre={responsableComun.responsableActualNombre ?? ''}
          enviando={enviando}
          onConfirmar={reclamarSeleccionados}
          onClose={() => setConfirmarReclamacion(false)}
        />
      )}

      {avisoReintegro && (
        <ConfirmarAvisoReintegroModal
          bien={avisoReintegro}
          enviando={enviandoAviso}
          onConfirmar={solicitarReintegro}
          onClose={() => setAvisoReintegro(null)}
        />
      )}

      {historialBienId !== null && (
        <HistorialBienModal
          bienId={historialBienId}
          onClose={() => setHistorialBienId(null)}
        />
      )}
    </div>
  );
}

function BienCard({
  bien,
  esMio,
  nombreUsuario,
  seleccionable,
  seleccionado,
  onToggleSeleccion,
  onSolicitarReintegro,
  onVerHistorial,
  onTenedorGuardado,
}: {
  bien: Bien;
  esMio: boolean;
  nombreUsuario: string;
  seleccionable: boolean;
  seleccionado: boolean;
  onToggleSeleccion: () => void;
  onSolicitarReintegro: () => void;
  onVerHistorial: () => void;
  onTenedorGuardado: (bien: Bien) => void;
}) {
  const toast = useToast();
  const [editando, setEditando] = useState(false);
  const [tenedorNombre, setTenedorNombre] = useState(bien.tenedorNombre ?? '');
  const [tenedorUbicacion, setTenedorUbicacion] = useState(bien.tenedorUbicacion ?? '');
  const [guardando, setGuardando] = useState(false);

  const guardarTenedor = async () => {
    setGuardando(true);
    try {
      const actualizado = await inventarioService.actualizarTenedor(
        bien.id,
        tenedorNombre.trim() || null,
        tenedorUbicacion.trim() || null,
      );
      toast.success('Nota guardada.');
      setEditando(false);
      onTenedorGuardado(actualizado);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setGuardando(false);
    }
  };

  return (
    <Card className={seleccionado ? 'ring-2 ring-udea-500' : ''}>
      <CardBody className="py-5">
        <div className="grid gap-5 sm:grid-cols-[1fr_auto]">
          <div className="flex gap-4">
            {/* Checkbox para selección múltiple */}
            {seleccionable && (
              <div className="flex items-start pt-1">
                <input
                  type="checkbox"
                  checked={seleccionado}
                  onChange={onToggleSeleccion}
                  className="h-5 w-5 rounded border-ink-300 text-udea-600 focus:ring-udea-500"
                />
              </div>
            )}

            <div className="flex-1">
              <h3 className="text-lg font-semibold text-ink-900">
                {oGuion(bien.descripcion)}
              </h3>

              <div className="mt-3 grid grid-cols-2 gap-x-6 gap-y-2">
                <Dato label="Código activo" valor={bien.codigoActivo} mono />
                <Dato label="N° Inventario" valor={oGuion(bien.numeroInventario)} />
                <Dato label="Marca" valor={oGuion(bien.marca)} />
                <Dato label="Serial" valor={oGuion(bien.serial)} />
                <Dato label="Ubicación" valor={oGuion(bien.ubicacion)} />
                <Dato
                  label="Responsable"
                  valor={esMio ? nombreUsuario || 'Usted' : oGuion(bien.responsableActualNombre)}
                  destacado={!esMio}
                />
              </div>

              {/* Nota de tenedor (solo para bienes propios) */}
              {esMio && !editando && (bien.tenedorNombre || bien.tenedorUbicacion) && (
                <div className="mt-4 rounded-lg border border-ink-200 bg-ink-50 px-4 py-3">
                  <p className="text-xs font-semibold uppercase tracking-wide text-ink-400">
                    Quién lo tiene
                  </p>
                  <p className="mt-1 text-base text-ink-800">
                    {bien.tenedorNombre ?? '—'}
                    {bien.tenedorUbicacion && (
                      <span className="text-ink-500"> · {bien.tenedorUbicacion}</span>
                    )}
                  </p>
                </div>
              )}

              {esMio && editando && (
                <div className="mt-4 space-y-3 rounded-lg border border-ink-200 bg-ink-50 px-4 py-3">
                  <div>
                    <label className="text-sm font-medium text-ink-600">Quién lo tiene</label>
                    <input
                      type="text"
                      value={tenedorNombre}
                      onChange={(e) => setTenedorNombre(e.target.value)}
                      placeholder="Nombre de la persona"
                      className="mt-1 w-full rounded-lg border border-ink-300 px-3 py-2 text-base focus:outline-none"
                    />
                  </div>
                  <div>
                    <label className="text-sm font-medium text-ink-600">Dónde está</label>
                    <input
                      type="text"
                      value={tenedorUbicacion}
                      onChange={(e) => setTenedorUbicacion(e.target.value)}
                      placeholder="Ubicación física, ej. Bodega 3, Oficina 201"
                      className="mt-1 w-full rounded-lg border border-ink-300 px-3 py-2 text-base focus:outline-none"
                    />
                  </div>
                  <div className="flex gap-2">
                    <Button size="sm" onClick={guardarTenedor} loading={guardando}>
                      Guardar
                    </Button>
                    <Button size="sm" variant="outline" onClick={() => setEditando(false)} disabled={guardando}>
                      Cancelar
                    </Button>
                  </div>
                </div>
              )}
            </div>
          </div>

          <div className="flex flex-col items-end justify-between gap-3">
            <span className="text-sm font-medium text-ink-500">
              {bien.estado === 'ACTIVO'
                ? 'Disponible'
                : bien.estado === 'EN_TRASLADO'
                  ? 'En traslado'
                  : bien.estado === 'REINTEGRADO'
                    ? 'Reintegrado'
                    : bien.estado}
            </span>

            {/* Historial de custodia — disponible para todos los bienes */}
            <button
              onClick={onVerHistorial}
              className="inline-flex items-center gap-1.5 text-sm font-medium text-ink-400 hover:text-udea-700 hover:underline transition-colors"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                <path strokeLinecap="round" strokeLinejoin="round" d="M12 6v6h4.5m4.5 0a9 9 0 1 1-18 0 9 9 0 0 1 18 0Z" />
              </svg>
              Historial
            </button>

            {esMio && bien.estado === 'ACTIVO' && !editando && (
              <button
                onClick={() => setEditando(true)}
                className="inline-flex items-center gap-1.5 text-sm font-medium text-udea-700 hover:underline"
              >
                <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                  <path strokeLinecap="round" strokeLinejoin="round" d="M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L10.582 16.07a4.5 4.5 0 01-1.897 1.13L6 18l.8-2.685a4.5 4.5 0 011.13-1.897l8.932-8.931zm0 0L19.5 7.125M18 14v4.75A2.25 2.25 0 0115.75 21H5.25A2.25 2.25 0 013 18.75V8.25A2.25 2.25 0 015.25 6H10" />
                </svg>
                {bien.tenedorNombre ? 'Editar nota' : 'Anotar quién lo tiene'}
              </button>
            )}

            {!esMio && bien.estado === 'ACTIVO' && (
              <div className="flex flex-col items-end gap-3">
                {bien.notificadoPorMi ? (
                  <span className="inline-flex items-center gap-1.5 text-sm font-medium text-ink-400">
                    <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                      <path strokeLinecap="round" strokeLinejoin="round" d="M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                    </svg>
                    Ya notificado
                  </span>
                ) : (
                  <button
                    onClick={onSolicitarReintegro}
                    className="inline-flex items-center gap-1.5 text-sm font-medium text-udea-700 hover:underline"
                  >
                    <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
                      <path strokeLinecap="round" strokeLinejoin="round" d="M14.857 17.082a23.848 23.848 0 005.454-1.31A8.967 8.967 0 0118 9.75v-.7V9A6 6 0 006 9v.75a8.967 8.967 0 01-2.312 6.022c1.733.64 3.56 1.085 5.455 1.31m5.714 0a24.255 24.255 0 01-5.714 0m5.714 0a3 3 0 11-5.714 0" />
                    </svg>
                    Notificar al responsable
                  </button>
                )}
              </div>
            )}
          </div>
        </div>
      </CardBody>
    </Card>
  );
}

/** Modal de confirmación para reclamación de múltiples bienes */
function ConfirmarReclamacionMultipleModal({
  bienes,
  responsableNombre,
  enviando,
  onConfirmar,
  onClose,
}: {
  bienes: Bien[];
  responsableNombre: string;
  enviando: boolean;
  onConfirmar: () => void;
  onClose: () => void;
}) {
  return (
    <div
      className="fixed inset-0 z-40 flex items-center justify-center bg-ink-900/50 p-4"
      role="dialog"
      aria-modal="true"
      onMouseDown={(e) => { if (e.target === e.currentTarget) onClose(); }}
    >
      <div className="flex max-h-[90vh] w-full max-w-lg flex-col overflow-hidden rounded-xl border border-ink-200 bg-white shadow-xl">
        <header className="shrink-0 border-b border-ink-100 px-7 py-5">
          <h2 className="text-xl font-semibold text-ink-900">Reportar que los tengo</h2>
        </header>
        <div className="overflow-y-auto px-7 py-6">
          <div className="space-y-5">
            <p className="text-base text-ink-600">
              Va a informar a{' '}
              <span className="font-semibold text-ink-900">{responsableNombre}</span>{' '}
              que tiene en su poder los siguientes{' '}
              <span className="font-semibold">{bienes.length} bienes</span> que figuran a su nombre:
            </p>

            <div className="max-h-60 space-y-2 overflow-y-auto">
              {bienes.map((bien) => (
                <div key={bien.id} className="rounded-lg border border-ink-200 bg-ink-50 px-4 py-2">
                  <p className="text-base font-medium text-ink-900">
                    {oGuion(bien.descripcion)}
                  </p>
                  <p className="text-sm text-ink-500">
                    <span className="font-mono">{bien.codigoActivo}</span> · Inv. {oGuion(bien.numeroInventario)}
                  </p>
                </div>
              ))}
            </div>

            <p className="text-sm text-ink-500">
              El responsable recibirá una reclamación y podrá generar el traslado correspondiente.
            </p>
          </div>
        </div>
        <footer className="flex shrink-0 justify-end gap-3 border-t border-ink-100 bg-ink-50 px-7 py-5">
          <Button variant="outline" onClick={onClose} disabled={enviando}>
            Cancelar
          </Button>
          <Button onClick={onConfirmar} loading={enviando}>
            Reportar {bienes.length} bien{bienes.length > 1 ? 'es' : ''}
          </Button>
        </footer>
      </div>
    </div>
  );
}

function Dato({
  label,
  valor,
  mono,
  destacado,
}: {
  label: string;
  valor: string;
  mono?: boolean;
  destacado?: boolean;
}) {
  return (
    <div>
      <p className="text-sm text-ink-400">{label}</p>
      <p
        className={`text-base ${mono ? 'font-mono' : ''} ${
          destacado ? 'font-semibold text-udea-700' : 'text-ink-800'
        }`}
      >
        {valor}
      </p>
    </div>
  );
}
