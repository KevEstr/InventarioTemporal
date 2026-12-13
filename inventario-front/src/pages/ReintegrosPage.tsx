import { useCallback, useEffect, useState } from 'react';
import { PageHeader } from '../components/layout/PageHeader';
import { Card, CardBody, CardHeader } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { Table, type Column } from '../components/ui/Table';
import { BadgeEstadoReintegro } from '../components/ui/Badge';
import { TextField } from '../components/ui/Field';
import { BienPicker } from '../components/bienes/BienPicker';
import { EmptyState, ErrorState, Spinner } from '../components/ui/States';
import { Paginador } from '../components/ui/Paginador';
import { RegistrarTicketModal } from '../components/reintegros/RegistrarTicketModal';
import { DetalleReintegroModal } from '../components/reintegros/DetalleReintegroModal';
import { useToast } from '../components/ui/toast';
import { usePagina } from '../hooks/usePagina';
import { inventarioService } from '../services/inventarioService';
import { reintegroService } from '../services/reintegroService';
import { avisoReintegroService } from '../services/avisoReintegroService';
import { getErrorMessage } from '../services/api';
import type { AvisoReintegro, Bien, Reintegro } from '../types';
import { formatearFecha, formatearFechaHora, oGuion } from '../utils/format';

type Tab = 'generar' | 'avisos' | 'historial';

export function ReintegrosPage() {
  const toast = useToast();
  const [tab, setTab] = useState<Tab>('generar');

  // Bienes propios disponibles para reintegrar.
  const [bienes, setBienes] = useState<Bien[]>([]);
  const [cargandoBienes, setCargandoBienes] = useState(true);
  const [telefono, setTelefono] = useState('');
  const [ubicacion, setUbicacion] = useState('');
  const [seleccion, setSeleccion] = useState<Set<string>>(new Set());
  const [generando, setGenerando] = useState(false);

  // Historial de reintegros paginado.
  const {
    pagina: paginaHistorial,
    loading: cargandoHistorial,
    error: errorHistorial,
    paginaActual: paginaHistorialActual,
    irA: irAPaginaHistorial,
    recargar: recargarHistorial,
  } = usePagina((p, s) => reintegroService.historial(p, s), 10);

  const historial = paginaHistorial?.contenido ?? [];
  const [ticketModal, setTicketModal] = useState<Reintegro | null>(null);
  const [detalleModal, setDetalleModal] = useState<Reintegro | null>(null);
  const [accion, setAccion] = useState<number | null>(null);

  // Avisos de reintegro recibidos
  const [avisos, setAvisos] = useState<AvisoReintegro[]>([]);
  const [cargandoAvisos, setCargandoAvisos] = useState(true);
  const [procesandoAviso, setProcesandoAviso] = useState<number | null>(null);

  // El contador de pendientes viene del endpoint dedicado, no del contenido de la página actual.
  // Usamos el total de la página cuando esté disponible para no hacer una llamada extra,
  // pero solo si estamos en la primera página y todos son pendientes.
  // Lo más preciso es simplemente contar los de la página visible como indicador local.
  const pendientes = historial.filter((r) => r.estado === 'PENDIENTE_TICKET').length;

  const cargarBienes = useCallback(() => {
    setCargandoBienes(true);
    inventarioService
      .misBienes()
      .then((data) => setBienes(data.filter((b) => b.estado === 'ACTIVO')))
      .catch((err) => toast.error(getErrorMessage(err)))
      .finally(() => setCargandoBienes(false));
  }, [toast]);

  const cargarHistorial = useCallback(() => {
    recargarHistorial();
  }, [recargarHistorial]);

  const cargarAvisos = useCallback(() => {
    setCargandoAvisos(true);
    avisoReintegroService
      .recibidos()
      .then(setAvisos)
      .catch(() => {})
      .finally(() => setCargandoAvisos(false));
  }, []);

  useEffect(() => {
    cargarBienes();
    cargarHistorial();
    cargarAvisos();
  }, [cargarBienes, cargarHistorial, cargarAvisos]);

  const toggle = (codigoActivo: string) => {
    setSeleccion((prev) => {
      const next = new Set(prev);
      if (next.has(codigoActivo)) {
        next.delete(codigoActivo);
      } else {
        next.add(codigoActivo);
      }
      return next;
    });
  };

  const generar = async () => {
    if (seleccion.size === 0) {
      toast.error('Seleccione al menos un bien para reintegrar.');
      return;
    }
    setGenerando(true);
    try {
      await reintegroService.crear({
        telefono: telefono.trim() || null,
        ubicacionFisica: ubicacion.trim() || null,
        numerosInventario: Array.from(seleccion), // son códigos de activo
      });
      toast.success(
        'Reintegro generado. Radique el ticket en soluciones.udea y regístrelo en el historial.',
      );
      setSeleccion(new Set());
      setTelefono('');
      setUbicacion('');
      cargarBienes();
      cargarHistorial();
      setTab('historial');
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setGenerando(false);
    }
  };

  const descargar = async (r: Reintegro) => {
    setAccion(r.id);
    try {
      await reintegroService.descargarDocumento(r.id);
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setAccion(null);
    }
  };

  const anular = async (r: Reintegro) => {
    setAccion(r.id);
    try {
      await reintegroService.anular(r.id);
      toast.info('Reintegro anulado. Los bienes vuelven a estar disponibles.');
      cargarBienes();
      cargarHistorial();
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setAccion(null);
    }
  };

  return (
    <div>
      <PageHeader
        title="Reintegros"
        description="Genere el reintegro de sus bienes y formalícelo con el número de ticket de soluciones.udea.edu.co."
      />

      {/* Aviso de pendientes */}
      {pendientes > 0 && (
        <div className="mb-6 flex items-center gap-3 rounded-lg border border-amber-200 bg-amber-50 px-5 py-3 text-amber-800">
          <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5 shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.8}>
            <path strokeLinecap="round" strokeLinejoin="round" d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" />
          </svg>
          <p className="text-base">
            Tiene <strong>{pendientes}</strong> reintegro(s) sin número de ticket. Regístrelo
            para formalizarlos.
          </p>
        </div>
      )}

      {/* Pestañas */}
      <div className="mb-6 flex gap-1 border-b border-ink-200">
        <TabButton activo={tab === 'generar'} onClick={() => setTab('generar')}>
          Generar reintegro
        </TabButton>
        <TabButton activo={tab === 'avisos'} onClick={() => setTab('avisos')}>
          Avisos {avisos.filter(a => a.estado === 'PENDIENTE').length > 0 && `(${avisos.filter(a => a.estado === 'PENDIENTE').length})`}
        </TabButton>
        <TabButton activo={tab === 'historial'} onClick={() => setTab('historial')}>
          Historial {historial.length > 0 && `(${historial.length})`}
        </TabButton>
      </div>

      {tab === 'generar' ? (
        <div className="grid gap-6 lg:grid-cols-5">
          <div className="lg:col-span-2">
            <Card>
              <CardHeader title="Datos de la solicitud" />
              <CardBody className="space-y-4">
                <TextField
                  label="Teléfono"
                  name="telefono"
                  value={telefono}
                  onChange={(e) => setTelefono(e.target.value)}
                  placeholder="Opcional"
                />
                <TextField
                  label="Ubicación física"
                  name="ubicacion"
                  value={ubicacion}
                  onChange={(e) => setUbicacion(e.target.value)}
                  placeholder="Opcional, ej. 19-323"
                />
                <Button
                  className="w-full"
                  onClick={generar}
                  loading={generando}
                  disabled={seleccion.size === 0}
                >
                  Generar reintegro ({seleccion.size})
                </Button>
              </CardBody>
            </Card>
          </div>

          <div className="lg:col-span-3">
            <Card>
              <CardHeader
                title="Mis bienes disponibles"
                description="Seleccione los bienes que desea reintegrar."
              />
              <CardBody>
                <BienPicker
                  bienes={bienes}
                  cargando={cargandoBienes}
                  seleccion={seleccion}
                  onToggle={toggle}
                  responsableElegido
                  vacioMsg="No tiene bienes disponibles para reintegrar."
                  altura="max-h-[32rem]"
                />
              </CardBody>
            </Card>
          </div>
        </div>
      ) : tab === 'avisos' ? (
        <AvisosReintegro
          avisos={avisos}
          cargando={cargandoAvisos}
          procesando={procesandoAviso}
          onGenerar={async (aviso) => {
            setProcesandoAviso(aviso.id);
            try {
              await avisoReintegroService.generarReintegro(aviso.id);
              toast.success('Reintegro generado. Registre el ticket para formalizarlo.');
              cargarAvisos();
              cargarHistorial();
              cargarBienes();
            } catch (err) {
              toast.error(getErrorMessage(err));
            } finally {
              setProcesandoAviso(null);
            }
          }}
          onRechazar={async (aviso) => {
            setProcesandoAviso(aviso.id);
            try {
              await avisoReintegroService.rechazar(aviso.id);
              toast.info('Aviso rechazado.');
              cargarAvisos();
            } catch (err) {
              toast.error(getErrorMessage(err));
            } finally {
              setProcesandoAviso(null);
            }
          }}
        />
      ) : (
        <HistorialReintegros
          historial={historial}
          cargando={cargandoHistorial}
          error={errorHistorial}
          accion={accion}
          paginaActual={paginaHistorialActual}
          totalPaginas={paginaHistorial?.totalPaginas ?? 0}
          total={paginaHistorial?.total ?? 0}
          tamano={paginaHistorial?.tamano ?? 10}
          onIrPagina={irAPaginaHistorial}
          onReintentar={cargarHistorial}
          onRegistrarTicket={setTicketModal}
          onDescargar={descargar}
          onAnular={anular}
          onVerDetalle={setDetalleModal}
        />
      )}

      {ticketModal && (
        <RegistrarTicketModal
          reintegro={ticketModal}
          onClose={() => setTicketModal(null)}
          onRegistrado={() => {
            setTicketModal(null);
            cargarHistorial();
          }}
        />
      )}

      {detalleModal && (
        <DetalleReintegroModal
          reintegro={detalleModal}
          onClose={() => setDetalleModal(null)}
        />
      )}
    </div>
  );
}

function TabButton({
  activo,
  onClick,
  children,
}: {
  activo: boolean;
  onClick: () => void;
  children: React.ReactNode;
}) {
  return (
    <button
      onClick={onClick}
      className={`border-b-2 px-5 py-3 text-base font-semibold transition-colors ${
        activo
          ? 'border-udea-600 text-udea-700'
          : 'border-transparent text-ink-500 hover:text-ink-800'
      }`}
    >
      {children}
    </button>
  );
}

interface HistorialProps {
  historial: Reintegro[];
  cargando: boolean;
  error: string | null;
  accion: number | null;
  paginaActual: number;
  totalPaginas: number;
  total: number;
  tamano: number;
  onIrPagina: (n: number) => void;
  onReintentar: () => void;
  onRegistrarTicket: (r: Reintegro) => void;
  onDescargar: (r: Reintegro) => void;
  onAnular: (r: Reintegro) => void;
  onVerDetalle: (r: Reintegro) => void;
}

function HistorialReintegros({
  historial,
  cargando,
  error,
  accion,
  paginaActual,
  totalPaginas,
  total,
  tamano,
  onIrPagina,
  onReintentar,
  onRegistrarTicket,
  onDescargar,
  onAnular,
  onVerDetalle,
}: HistorialProps) {
  if (cargando && historial.length === 0) {
    return <Spinner />;
  }
  if (error) {
    return <ErrorState message={error} onRetry={onReintentar} />;
  }
  if (historial.length === 0 && paginaActual === 0) {
    return (
      <Card>
        <CardBody>
          <EmptyState
            title="Sin reintegros"
            description="Aún no ha generado ninguna solicitud de reintegro."
          />
        </CardBody>
      </Card>
    );
  }

  const columns: Column<Reintegro>[] = [
    {
      header: 'Bienes',
      cell: (r) => <CeldaBienes reintegro={r} onVerDetalle={() => onVerDetalle(r)} />,
    },
    {
      header: 'Ticket',
      cell: (r) => (
        <span className="font-medium text-ink-900">{oGuion(r.numeroTicket)}</span>
      ),
    },
    { header: 'Fecha', cell: (r) => formatearFecha(r.fechaSolicitud) },
    {
      header: 'Estado',
      cell: (r) => <BadgeEstadoReintegro estado={r.estado} />,
    },
    {
      header: '',
      className: 'text-right',
      cell: (r) => {
        const pendiente = r.estado === 'PENDIENTE_TICKET';
        return (
          <div className="flex items-center justify-end gap-2 whitespace-nowrap">
            <button
              onClick={() => onDescargar(r)}
              disabled={accion === r.id}
              className="rounded-lg border border-ink-200 px-3 py-1.5 text-sm font-medium text-ink-600 hover:bg-ink-50 disabled:opacity-50"
            >
              Descargar
            </button>
            {pendiente ? (
              <button
                onClick={() => onRegistrarTicket(r)}
                disabled={accion === r.id}
                className="rounded-lg bg-udea-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-udea-700 disabled:opacity-50"
              >
                Registrar ticket
              </button>
            ) : (
              <button
                onClick={() => onVerDetalle(r)}
                disabled={accion === r.id}
                className="rounded-lg border border-ink-200 px-3 py-1.5 text-sm font-medium text-ink-600 hover:bg-ink-50 disabled:opacity-50"
              >
                Ver detalle
              </button>
            )}
            {pendiente && (
              <button
                onClick={() => onAnular(r)}
                disabled={accion === r.id}
                className="rounded-lg border border-ink-200 px-3 py-1.5 text-sm font-medium text-ink-500 hover:bg-ink-50 disabled:opacity-50"
              >
                Anular
              </button>
            )}
          </div>
        );
      },
    },
  ];

  return (
    <div className="space-y-4">
      <Card>
        <div className="p-4">
          <Table columns={columns} rows={historial} keyFor={(r) => r.id} />

          <Paginador
            paginaActual={paginaActual}
            totalPaginas={totalPaginas}
            total={total}
            tamano={tamano}
            onIr={onIrPagina}
            loading={cargando}
          />
        </div>
      </Card>
    </div>
  );
}

function CeldaBienes({
  reintegro,
  onVerDetalle,
}: {
  reintegro: Reintegro;
  onVerDetalle: () => void;
}) {
  const item = reintegro.items[0];
  const extras = reintegro.items.length - 1;

  return (
    <button onClick={onVerDetalle} className="group text-left">
      <p className="font-semibold leading-snug text-ink-900 transition-colors group-hover:text-udea-700">
        {oGuion(item?.descripcion)}
      </p>
      {extras > 0 ? (
        <p className="mt-0.5 text-xs font-medium text-udea-600 group-hover:underline">
          +{extras} bien{extras > 1 ? 'es' : ''} más · Ver todos
        </p>
      ) : (
        <p className="mt-0.5 font-mono text-xs text-ink-400">
          Inv. {oGuion(item?.numeroInventario)}
        </p>
      )}
    </button>
  );
}


function AvisosReintegro({
  avisos,
  cargando,
  procesando,
  onGenerar,
  onRechazar,
}: {
  avisos: AvisoReintegro[];
  cargando: boolean;
  procesando: number | null;
  onGenerar: (aviso: AvisoReintegro) => void;
  onRechazar: (aviso: AvisoReintegro) => void;
}) {
  const pendientes = avisos.filter((a) => a.estado === 'PENDIENTE');

  if (cargando) {
    return <Spinner />;
  }
  if (pendientes.length === 0) {
    return (
      <Card>
        <CardBody>
          <EmptyState
            title="Sin avisos pendientes"
            description="Cuando alguien reporte que tiene bienes suyos en su poder, le aparecerá aquí la notificación."
          />
        </CardBody>
      </Card>
    );
  }

  return (
    <div className="space-y-4">
      {pendientes.map((aviso) => (
        <Card key={aviso.id}>
          <CardBody className="px-6 py-6">
            {/* Encabezado: quién reporta */}
            <div className="flex items-center gap-3">
              <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-udea-50">
                <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5 text-udea-600" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={1.8}>
                  <path strokeLinecap="round" strokeLinejoin="round" d="M14.857 17.082a23.848 23.848 0 005.454-1.31A8.967 8.967 0 0118 9.75v-.7V9A6 6 0 006 9v.75a8.967 8.967 0 01-2.312 6.022c1.733.64 3.56 1.085 5.455 1.31m5.714 0a24.255 24.255 0 01-5.714 0m5.714 0a3 3 0 11-5.714 0" />
                </svg>
              </div>
              <div>
                <p className="text-base font-semibold text-ink-900">{aviso.reportanteNombre}</p>
                <p className="text-sm text-ink-500">{formatearFechaHora(aviso.createdAt)}</p>
              </div>
            </div>

            {/* Mensaje */}
            <p className="mt-4 text-base text-ink-700">
              Reporta que tiene en su poder los siguientes bienes que figuran a su nombre:
            </p>

            {/* Bienes */}
            <div className="mt-4 space-y-2">
              {aviso.items.map((item, i) => (
                <div key={i} className="rounded-lg border border-ink-200 bg-ink-50 px-4 py-3">
                  <p className="text-base font-semibold text-ink-900">
                    {oGuion(item.descripcion)}
                  </p>
                  <p className="mt-1 text-sm text-ink-500">
                    <span className="font-mono">{item.codigoActivo}</span> · Inv. {oGuion(item.numeroInventario)}
                  </p>
                </div>
              ))}
            </div>

            {aviso.observaciones && (
              <p className="mt-4 rounded-lg bg-ink-50 px-4 py-3 text-sm italic text-ink-600">
                "{aviso.observaciones}"
              </p>
            )}

            {/* Acciones */}
            <div className="mt-6 flex gap-3">
              <Button
                size="sm"
                onClick={() => onGenerar(aviso)}
                loading={procesando === aviso.id}
                disabled={procesando !== null}
              >
                Generar reintegro
              </Button>
              <Button
                variant="outline"
                size="sm"
                onClick={() => onRechazar(aviso)}
                disabled={procesando !== null}
              >
                Descartar
              </Button>
            </div>
          </CardBody>
        </Card>
      ))}
    </div>
  );
}
