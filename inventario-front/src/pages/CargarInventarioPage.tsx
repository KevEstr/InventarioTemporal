import { useState, type ChangeEvent, type DragEvent } from 'react';
import { PageHeader } from '../components/layout/PageHeader';
import { Card, CardBody, CardHeader } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { useToast } from '../components/ui/toast';
import { getErrorMessage } from '../services/api';
import { inventarioService } from '../services/inventarioService';
import type { CandidatoCruce, CargaInventarioResult, ParCandidato, TrasladoCompletado } from '../types';
import { oGuion } from '../utils/format';

export function CargarInventarioPage() {
  const toast = useToast();
  const [archivo, setArchivo] = useState<File | null>(null);
  const [arrastrando, setArrastrando] = useState(false);
  const [enviando, setEnviando] = useState(false);
  const [resultado, setResultado] = useState<CargaInventarioResult | null>(null);

  const seleccionar = (file: File | undefined) => {
    if (!file) return;
    if (!file.name.toLowerCase().endsWith('.xlsx')) {
      toast.error('El archivo debe tener extensión .xlsx');
      return;
    }
    setArchivo(file);
    setResultado(null);
  };

  const onInputChange = (e: ChangeEvent<HTMLInputElement>) => {
    seleccionar(e.target.files?.[0]);
  };

  const onDrop = (e: DragEvent<HTMLDivElement>) => {
    e.preventDefault();
    setArrastrando(false);
    seleccionar(e.dataTransfer.files?.[0]);
  };

  const cargar = async () => {
    if (!archivo) return;
    setEnviando(true);
    try {
      const data = await inventarioService.cargar(archivo);
      setResultado(data);
      toast.success(`Inventario de ${data.responsable.nombre} cargado correctamente.`);
      setArchivo(null);
    } catch (error) {
      toast.error(getErrorMessage(error));
    } finally {
      setEnviando(false);
    }
  };

  /** Cuando el usuario confirma un cruce manual, actualizamos el resultado local. */
  const onCruceConfirmado = (
    trasladoId: number,
    completado: TrasladoCompletado | null,
  ) => {
    setResultado((prev) => {
      if (!prev) return prev;
      // Remover el candidato resuelto.
      const candidatosCruce = prev.candidatosCruce.filter(
        (c) => c.trasladoId !== trasladoId,
      );
      // Si el traslado quedó completo, agregarlo a completados.
      const trasladosCompletados = completado
        ? [...prev.trasladosCompletados, completado]
        : prev.trasladosCompletados;
      return { ...prev, candidatosCruce, trasladosCompletados };
    });

    if (completado) {
      toast.success(
        `Traslado ${oGuion(completado.numero)} completado: ${completado.bienesTransferidos} bien(es) transferido(s).`,
      );
    } else {
      toast.success('Confirmación registrada. El traslado sigue pendiente hasta cubrir todos los ítems.');
    }
  };

  const hayCandidatos =
    resultado !== null && resultado.candidatosCruce.length > 0;

  return (
    <div>
      <PageHeader
        title="Cargar inventario"
        description="Suba el archivo «Control de Bienes» en formato Excel (.xlsx). El sistema registrará los bienes y completará automáticamente los traslados pendientes del responsable."
      />

      <div className="grid gap-6 lg:grid-cols-5">
        {/* Columna izquierda: uploader + candidatos fuzzy */}
        <div className="space-y-6 lg:col-span-3">
          <Card>
            <CardHeader title="Archivo de Control de Bienes" />
            <CardBody>
              <div
                onDragOver={(e) => { e.preventDefault(); setArrastrando(true); }}
                onDragLeave={() => setArrastrando(false)}
                onDrop={onDrop}
                className={`flex flex-col items-center justify-center gap-2 rounded-md border-2 border-dashed px-6 py-10 text-center transition-colors ${
                  arrastrando
                    ? 'border-udea-500 bg-udea-50'
                    : 'border-ink-200 bg-ink-50'
                }`}
              >
                <p className="text-lg text-ink-600">Arrastre el archivo aquí o</p>
                <label className="cursor-pointer">
                  <span className="text-lg font-semibold text-udea-700 underline underline-offset-2">
                    seleccione un archivo
                  </span>
                  <input
                    type="file"
                    accept=".xlsx"
                    className="sr-only"
                    onChange={onInputChange}
                  />
                </label>
                <p className="text-base text-ink-400">Formato admitido: .xlsx</p>
              </div>

              {archivo && (
                <div className="mt-4 flex items-center justify-between rounded-lg border border-ink-200 bg-white px-4 py-3">
                  <div className="min-w-0">
                    <p className="truncate text-base font-semibold text-ink-900">
                      {archivo.name}
                    </p>
                    <p className="text-sm text-ink-400">
                      {(archivo.size / 1024).toFixed(0)} KB
                    </p>
                  </div>
                  <Button
                    variant="ghost"
                    size="sm"
                    onClick={() => setArchivo(null)}
                    disabled={enviando}
                  >
                    Quitar
                  </Button>
                </div>
              )}

              <div className="mt-6 flex justify-end">
                <Button size="lg" onClick={cargar} disabled={!archivo} loading={enviando}>
                  Cargar inventario
                </Button>
              </div>
            </CardBody>
          </Card>

          {/* Sección de candidatos fuzzy — solo aparece si hay posibles coincidencias */}
          {hayCandidatos && (
            <CandidatosCruce
              candidatos={resultado!.candidatosCruce}
              onConfirmado={onCruceConfirmado}
            />
          )}
        </div>

        {/* Columna derecha: resumen */}
        <div className="lg:col-span-2">
          <Card>
            <CardHeader title="Resultado de la carga" />
            <CardBody>
              {!resultado ? (
                <p className="text-base text-ink-500">
                  Aún no se ha cargado ningún archivo. El resumen aparecerá aquí.
                </p>
              ) : (
                <ResumenCarga resultado={resultado} />
              )}
            </CardBody>
          </Card>
        </div>
      </div>
    </div>
  );
}

// ---------------------------------------------------------------------------
// Sección de candidatos fuzzy
// ---------------------------------------------------------------------------

function CandidatosCruce({
  candidatos,
  onConfirmado,
}: {
  candidatos: CandidatoCruce[];
  onConfirmado: (trasladoId: number, completado: TrasladoCompletado | null) => void;
}) {
  return (
    <div className="space-y-4">
      {/* Aviso explicativo */}
      <div className="flex items-start gap-3 rounded-xl border border-amber-200 bg-amber-50 px-5 py-4">
        <svg
          xmlns="http://www.w3.org/2000/svg"
          className="mt-0.5 h-5 w-5 shrink-0 text-amber-500"
          fill="none"
          viewBox="0 0 24 24"
          stroke="currentColor"
          strokeWidth={2}
        >
          <path
            strokeLinecap="round"
            strokeLinejoin="round"
            d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126ZM12 15.75h.008v.008H12v-.008Z"
          />
        </svg>
        <div>
          <p className="text-sm font-semibold text-amber-800">
            Se encontraron posibles coincidencias aproximadas
          </p>
          <p className="mt-1 text-sm text-amber-700">
            Algunos bienes del Excel tienen códigos muy similares a ítems de traslados
            pendientes pero no son idénticos. Revise cada par y confirme si son el
            mismo bien o no.
          </p>
        </div>
      </div>

      {candidatos.map((candidato) => (
        <TarjetaCandidato
          key={candidato.trasladoId}
          candidato={candidato}
          onConfirmado={onConfirmado}
        />
      ))}
    </div>
  );
}

function TarjetaCandidato({
  candidato,
  onConfirmado,
}: {
  candidato: CandidatoCruce;
  onConfirmado: (trasladoId: number, completado: TrasladoCompletado | null) => void;
}) {
  const toast = useToast();
  const [confirmados, setConfirmados] = useState<Set<number>>(new Set());
  const [rechazados, setRechazados] = useState<Set<number>>(new Set());
  const [enviando, setEnviando] = useState(false);

  const pendientes = candidato.pares.filter(
    (p) => !confirmados.has(p.itemTrasladoId) && !rechazados.has(p.itemTrasladoId),
  );
  const paresConfirmados = candidato.pares.filter((p) => confirmados.has(p.itemTrasladoId));
  const todosDecididos = pendientes.length === 0;

  const rechazar = (itemId: number) =>
    setRechazados((prev) => new Set([...prev, itemId]));
  const confirmar = (itemId: number) =>
    setConfirmados((prev) => new Set([...prev, itemId]));

  const aplicarConfirmados = async () => {
    if (paresConfirmados.length === 0 && rechazados.size === 0) return;
    setEnviando(true);
    try {
      // Enviar decisión completa: confirmados Y rechazados.
      const todasLasDecisiones = candidato.pares.map((p) => ({
        itemTrasladoId: p.itemTrasladoId,
        confirmado: confirmados.has(p.itemTrasladoId),
        codigoActivoExcel: p.codigoActivoExcel,
        numeroInventarioExcel: p.numeroInventarioExcel,
      }));
      const completado = await inventarioService.confirmarCruce(
        candidato.trasladoId,
        todasLasDecisiones,
      );
      onConfirmado(candidato.trasladoId, completado);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setEnviando(false);
    }
  };

  return (
    <div className="overflow-hidden rounded-xl border border-ink-200 bg-white shadow-sm">
      {/* Encabezado compacto */}
      <div className="flex items-center justify-between border-b border-ink-100 bg-ink-50 px-5 py-3">
        <div className="flex items-center gap-3">
          <span className="text-sm font-semibold text-ink-700">
            Traslado {oGuion(candidato.numero)}
          </span>
          <span className="text-ink-300">·</span>
          <span className="text-sm text-ink-500">
            {candidato.origen} → {candidato.destino}
          </span>
        </div>
        <span className="rounded-full bg-amber-100 px-2.5 py-0.5 text-xs font-medium text-amber-700">
          {candidato.pares.length} posible{candidato.pares.length > 1 ? 's' : ''}
        </span>
      </div>

      {/* Pares */}
      <div className="divide-y divide-ink-100 px-6">
        {candidato.pares.map((par) => (
          <ParCandidatoCard
            key={par.itemTrasladoId}
            par={par}
            confirmado={confirmados.has(par.itemTrasladoId)}
            rechazado={rechazados.has(par.itemTrasladoId)}
            onConfirmar={() => confirmar(par.itemTrasladoId)}
            onRechazar={() => rechazar(par.itemTrasladoId)}
          />
        ))}
      </div>

      {/* Pie de acción */}
      {todosDecididos && (
        <div className="border-t border-ink-100 bg-ink-50 px-5 py-3">
          {paresConfirmados.length > 0 ? (
            <div className="flex items-center justify-between gap-4">
              <p className="text-sm text-ink-600">
                <span className="font-semibold text-udea-700">{paresConfirmados.length}</span> confirmado(s),{' '}
                <span className="font-semibold">{candidato.pares.length - paresConfirmados.length}</span> rechazado(s).
              </p>
              <Button size="sm" onClick={aplicarConfirmados} loading={enviando}>
                Aplicar y cerrar traslado
              </Button>
            </div>
          ) : (
            <div className="flex items-center justify-between gap-4">
              <p className="text-sm text-ink-500">
                Todos rechazados. El traslado se cerrará sin transferir estos bienes.
              </p>
              <Button size="sm" variant="outline" onClick={aplicarConfirmados} loading={enviando}>
                Cerrar traslado
              </Button>
            </div>
          )}
        </div>
      )}
    </div>
  );
}

function ParCandidatoCard({
  par,
  confirmado,
  rechazado,
  onConfirmar,
  onRechazar,
}: {
  par: ParCandidato;
  confirmado: boolean;
  rechazado: boolean;
  onConfirmar: () => void;
  onRechazar: () => void;
}) {
  const decidido = confirmado || rechazado;

  return (
    <div className={`py-6 transition-opacity ${rechazado ? 'opacity-50' : ''}`}>
      {/* Comparación lado a lado */}
      <div className="grid grid-cols-[1fr_auto_1fr] items-start gap-4">
        {/* Columna izquierda: traslado */}
        <div className={`rounded-lg border px-4 py-4 ${confirmado ? 'border-udea-200 bg-udea-50' : 'border-ink-200 bg-ink-50'}`}>
          <p className="mb-2 text-xs font-semibold uppercase tracking-wide text-ink-400">
            En el traslado
          </p>
          <p className="text-sm font-semibold leading-snug text-ink-900">
            {oGuion(par.descripcionTraslado)}
          </p>
          <p className="mt-2 font-mono text-xs text-ink-600">{par.codigoActivoTraslado}</p>
          <p className="font-mono text-xs text-ink-500">Inv. {oGuion(par.numeroInventarioTraslado)}</p>
        </div>

        {/* Separador central */}
        <div className="flex h-full items-center justify-center pt-7">
          <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4 text-ink-300" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
            <path strokeLinecap="round" strokeLinejoin="round" d="M8.25 4.5l7.5 7.5-7.5 7.5" />
          </svg>
        </div>

        {/* Columna derecha: excel */}
        <div className={`rounded-lg border px-4 py-4 ${confirmado ? 'border-udea-200 bg-udea-50' : 'border-ink-200 bg-white'}`}>
          <p className="mb-2 text-xs font-semibold uppercase tracking-wide text-ink-400">
            En tu Excel
          </p>
          <p className="text-sm font-semibold leading-snug text-ink-900">
            {oGuion(par.descripcionExcel)}
          </p>
          <p className="mt-2 font-mono text-xs text-ink-600">{par.codigoActivoExcel}</p>
          <p className="font-mono text-xs text-ink-500">Inv. {oGuion(par.numeroInventarioExcel)}</p>
        </div>
      </div>

      {/* Badges de diferencia */}
      <div className="mt-4 flex flex-wrap gap-2">
        <DiferenciaBadge campo="Código activo" distancia={par.similitudCodigo} />
        <DiferenciaBadge campo="N° inventario" distancia={par.similitudInventario} />
      </div>

      {/* Botones / estado */}
      <div className="mt-4">
        {!decidido && (
          <div className="flex gap-2">
            <Button size="sm" onClick={onConfirmar}>
              Sí, es el mismo bien
            </Button>
            <Button size="sm" variant="outline" onClick={onRechazar}>
              No es el mismo
            </Button>
          </div>
        )}
        {confirmado && (
          <span className="inline-flex items-center gap-1.5 text-sm font-medium text-udea-700">
            <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path strokeLinecap="round" strokeLinejoin="round" d="m4.5 12.75 6 6 9-13.5" />
            </svg>
            Confirmado como el mismo bien
          </span>
        )}
        {rechazado && (
          <span className="inline-flex items-center gap-1.5 text-sm font-medium text-ink-400">
            <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
              <path strokeLinecap="round" strokeLinejoin="round" d="M6 18 18 6M6 6l12 12" />
            </svg>
            Rechazado — no es el mismo
          </span>
        )}
      </div>
    </div>
  );
}

function DiferenciaBadge({ campo, distancia }: { campo: string; distancia: number }) {
  if (distancia === 0) {
    return (
      <span className="inline-flex items-center gap-1 rounded-full bg-udea-100 px-2.5 py-1 text-xs font-medium text-udea-700">
        <svg xmlns="http://www.w3.org/2000/svg" className="h-3 w-3" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2.5}>
          <path strokeLinecap="round" strokeLinejoin="round" d="m4.5 12.75 6 6 9-13.5" />
        </svg>
        {campo}: idéntico
      </span>
    );
  }
  const descripcion =
    distancia === 1
      ? '1 carácter diferente'
      : `${distancia} caracteres diferentes`;
  return (
    <span className="inline-flex items-center gap-1 rounded-full bg-amber-100 px-2.5 py-1 text-xs font-medium text-amber-700">
      <svg xmlns="http://www.w3.org/2000/svg" className="h-3 w-3" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2.5}>
        <path strokeLinecap="round" strokeLinejoin="round" d="M12 9v3.75m9-.75a9 9 0 1 1-18 0 9 9 0 0 1 18 0Zm-9 3.75h.008v.008H12v-.008Z" />
      </svg>
      {campo}: {descripcion}
    </span>
  );
}

// ---------------------------------------------------------------------------
// Resumen de carga
// ---------------------------------------------------------------------------

function ResumenCarga({ resultado }: { resultado: CargaInventarioResult }) {
  const { responsable } = resultado;
  return (
    <div className="space-y-5">
      <div>
        <p className="text-lg font-semibold text-ink-900">{responsable.nombre}</p>
        <p className="text-base text-ink-500">
          Cédula {responsable.cedula} · {oGuion(responsable.facultad)}
        </p>
      </div>

      <dl className="divide-y divide-ink-100 rounded-lg border border-ink-200">
        <ResumenFila etiqueta="Bienes leídos del archivo" valor={resultado.totalLeidos} />
        <ResumenFila etiqueta="Registrados por primera vez" valor={resultado.nuevos} />
        <ResumenFila etiqueta="Actualizados" valor={resultado.actualizados} />
      </dl>

      <div>
        <p className="mb-2 text-base font-semibold text-ink-700">
          Traslados completados con esta carga
        </p>
        {resultado.trasladosCompletados.length === 0 ? (
          <p className="text-base text-ink-500">
            No se completó ningún traslado con esta carga.
          </p>
        ) : (
          <ul className="space-y-2">
            {resultado.trasladosCompletados.map((t) => (
              <li
                key={t.trasladoId}
                className="rounded-lg border border-udea-200 bg-udea-50 px-4 py-3 text-base text-udea-800"
              >
                Traslado {oGuion(t.numero)} · {t.origen} → {t.destino} ·{' '}
                {t.bienesTransferidos} bien(es)
              </li>
            ))}
          </ul>
        )}
      </div>

      {resultado.candidatosCruce.length > 0 && (
        <div className="flex items-center gap-2 rounded-lg border border-amber-200 bg-amber-50 px-4 py-3">
          <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4 shrink-0 text-amber-500" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
            <path strokeLinecap="round" strokeLinejoin="round" d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126ZM12 15.75h.008v.008H12v-.008Z" />
          </svg>
          <p className="text-sm text-amber-700">
            <span className="font-semibold">{resultado.candidatosCruce.length}</span> traslado(s) con posibles coincidencias aproximadas requieren revisión.
          </p>
        </div>
      )}
    </div>
  );
}

function ResumenFila({ etiqueta, valor }: { etiqueta: string; valor: number }) {
  return (
    <div className="flex items-center justify-between px-4 py-3">
      <dt className="text-base text-ink-600">{etiqueta}</dt>
      <dd className="text-2xl font-bold text-udea-700">{valor}</dd>
    </div>
  );
}
