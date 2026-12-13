import { useState } from 'react';
import { PageHeader } from '../components/layout/PageHeader';
import { Card } from '../components/ui/Card';
import { Table, type Column } from '../components/ui/Table';
import { Button } from '../components/ui/Button';
import { Paginador } from '../components/ui/Paginador';
import { BadgeEstadoTraslado } from '../components/ui/Badge';
import { Spinner, ErrorState, EmptyState } from '../components/ui/States';
import { usePagina } from '../hooks/usePagina';
import { trasladoService } from '../services/trasladoService';
import type { Traslado } from '../types';
import { formatearFecha, oGuion } from '../utils/format';
import { CrearTrasladoModal } from '../components/traslados/CrearTrasladoModal';
import { TrasladoDetalle } from '../components/traslados/TrasladoDetalle';

type Tab = 'pendientes' | 'historial';
type Direccion = 'todos' | 'enviados' | 'recibidos';
type Rol = 'ORIGEN' | 'DESTINO' | undefined;

function toRol(d: Direccion): Rol {
  if (d === 'enviados') return 'ORIGEN';
  if (d === 'recibidos') return 'DESTINO';
  return undefined;
}

// ---------------------------------------------------------------------------
// Página principal
// ---------------------------------------------------------------------------

export function TrasladosPage() {
  const [tab, setTab] = useState<Tab>('pendientes');
  const [creando, setCreando] = useState(false);
  const [detalleId, setDetalleId] = useState<number | null>(null);
  const [reloadKey, setReloadKey] = useState(0);

  const recargar = () => setReloadKey((k) => k + 1);

  return (
    <div>
      <PageHeader
        title="Traslados"
        description="Un traslado entrega sus bienes a otro responsable y se confirma cuando la persona destino carga el Excel de su inventario."
        action={<Button onClick={() => setCreando(true)}>Nuevo traslado</Button>}
      />

      <div className="mb-6 flex gap-1 border-b border-ink-200">
        <TabBtn activo={tab === 'pendientes'} onClick={() => setTab('pendientes')}>
          Pendientes
        </TabBtn>
        <TabBtn activo={tab === 'historial'} onClick={() => setTab('historial')}>
          Historial
        </TabBtn>
      </div>

      {tab === 'pendientes' ? (
        <TrasladosPendientes
          key={reloadKey}
          onDetalle={setDetalleId}
          onCrear={() => setCreando(true)}
        />
      ) : (
        <TrasladosHistorial key={reloadKey} onDetalle={setDetalleId} />
      )}

      {creando && (
        <CrearTrasladoModal
          onClose={() => setCreando(false)}
          onCreado={() => { setCreando(false); recargar(); }}
        />
      )}

      {detalleId !== null && (
        <TrasladoDetalle
          trasladoId={detalleId}
          onClose={() => setDetalleId(null)}
          onCambio={recargar}
        />
      )}
    </div>
  );
}

// ---------------------------------------------------------------------------
// Filtro de dirección
// ---------------------------------------------------------------------------

function FiltroDireccion({ valor, onChange }: { valor: Direccion; onChange: (v: Direccion) => void }) {
  const opciones: { value: Direccion; label: string; icon: React.ReactNode }[] = [
    {
      value: 'todos',
      label: 'Todos',
      icon: (
        <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
          <path strokeLinecap="round" strokeLinejoin="round" d="M8.25 6.75h12M8.25 12h12m-12 5.25h12M3.75 6.75h.007v.008H3.75V6.75Zm.375 0a.375.375 0 1 1-.75 0 .375.375 0 0 1 .75 0ZM3.75 12h.007v.008H3.75V12Zm.375 0a.375.375 0 1 1-.75 0 .375.375 0 0 1 .75 0Zm-.375 5.25h.007v.008H3.75v-.008Zm.375 0a.375.375 0 1 1-.75 0 .375.375 0 0 1 .75 0Z" />
        </svg>
      ),
    },
    {
      value: 'enviados',
      label: 'Enviados por mí',
      icon: (
        <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
          <path strokeLinecap="round" strokeLinejoin="round" d="M6 12 3.269 3.125A59.769 59.769 0 0 1 21.485 12 59.768 59.768 0 0 1 3.27 20.875L5.999 12Zm0 0h7.5" />
        </svg>
      ),
    },
    {
      value: 'recibidos',
      label: 'Recibidos para mí',
      icon: (
        <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2}>
          <path strokeLinecap="round" strokeLinejoin="round" d="M9 3.75H6.912a2.25 2.25 0 0 0-2.15 1.588L2.35 13.177a2.25 2.25 0 0 0-.1.661V18a2.25 2.25 0 0 0 2.25 2.25h15A2.25 2.25 0 0 0 21.75 18v-4.162c0-.224-.034-.447-.1-.661L19.24 5.338a2.25 2.25 0 0 0-2.15-1.588H15M2.25 13.5h3.86a2.25 2.25 0 0 1 2.012 1.244l.256.512a2.25 2.25 0 0 0 2.013 1.244h3.218a2.25 2.25 0 0 0 2.013-1.244l.256-.512a2.25 2.25 0 0 1 2.013-1.244h3.859M12 3v8.25m0 0-3-3m3 3 3-3" />
        </svg>
      ),
    },
  ];

  return (
    <div className="space-y-3">
      <div className="flex items-center gap-1 rounded-xl border border-ink-200 bg-ink-50 p-1">
        {opciones.map((op) => (
          <button
            key={op.value}
            onClick={() => onChange(op.value)}
            className={`flex items-center gap-2 rounded-lg px-3.5 py-2 text-sm font-medium transition-all ${
              valor === op.value
                ? 'bg-white text-udea-700 shadow-sm ring-1 ring-ink-200'
                : 'text-ink-500 hover:text-ink-800'
            }`}
          >
            {op.icon}
            {op.label}
          </button>
        ))}
      </div>
      <GuiaDireccion direccion={valor} />
    </div>
  );
}

function GuiaDireccion({ direccion }: { direccion: Direccion }) {
  const guias: Record<Direccion, { titulo: string; texto: React.ReactNode }> = {
    todos: {
      titulo: 'Acá verás todos sus traslados',
      texto: (
        <>
          Aparecen tanto los que <strong>enviaste </strong>
           como los que <strong>te enviaron</strong>.
        </>
      ),
    },
    enviados: {
      titulo: 'Estos son los traslados que has generado',
      texto: (
        <>
          <strong>Entregas</strong> los bienes y la persona destino los recibe. Cuando
          envies el documento por correo, el destino deberá confirmarlo cargando su inventario para que el sistema haga el cruce.
        </>
      ),
    },
    recibidos: {
      titulo: 'Estos son los traslados que te han generado',
      texto: (
        <>
          <strong>Para recibir</strong> los bienes, debes confirmarlos en la
          sección <strong>“Cargar inventario”</strong> y subir el Excel con sus bienes: el
          sistema cruzará la información y completará el traslado automáticamente.
        </>
      ),
    },
  };

  const guia = guias[direccion];

  return (
    <div className="rounded-lg border border-udea-200 bg-udea-50 px-5 py-3.5">
      <p className="text-sm font-semibold text-udea-800">{guia.titulo}</p>
      <p className="mt-0.5 text-sm leading-relaxed text-udea-700">{guia.texto}</p>
    </div>
  );
}

// ---------------------------------------------------------------------------
// Vista: Pendientes
// ---------------------------------------------------------------------------

function TrasladosPendientes({ onDetalle, onCrear }: {
  onDetalle: (id: number) => void;
  onCrear: () => void;
}) {
  const [direccion, setDireccion] = useState<Direccion>('todos');
  const rol = toRol(direccion);

  const { pagina, loading, error, paginaActual, irA, recargar } = usePagina(
    (p, s) => trasladoService.listar(p, s, rol, false),
    10,
    [rol],
  );

  const rows = pagina?.contenido ?? [];
  const columns = useColumns(onDetalle);

  if (loading && !pagina) return <Spinner />;
  if (error) return <ErrorState message={error} onRetry={recargar} />;

  return (
    <div className="space-y-4">
      <FiltroDireccion valor={direccion} onChange={setDireccion} />
      {rows.length === 0 ? (
        <Card>
          <div className="p-6">
            <EmptyState
              title={
                direccion === 'todos' ? 'No hay traslados pendientes'
                : direccion === 'enviados' ? 'No hay traslados pendientes enviados por usted'
                : 'No hay traslados pendientes recibidos para usted'
              }
              description={
                direccion === 'todos'
                  ? 'Todos sus traslados están completados o aún no ha generado ninguno.'
                  : 'Cambie el filtro para ver otros traslados.'
              }
              action={direccion === 'todos' ? <Button onClick={onCrear}>Nuevo traslado</Button> : undefined}
            />
          </div>
        </Card>
      ) : (
        <Card>
          <div className="p-4">
            <Table columns={columns} rows={rows} keyFor={(t) => t.id} />
            {pagina && (
              <Paginador
                paginaActual={paginaActual}
                totalPaginas={pagina.totalPaginas}
                total={pagina.total}
                tamano={pagina.tamano}
                onIr={irA}
                loading={loading}
              />
            )}
          </div>
        </Card>
      )}
    </div>
  );
}

// ---------------------------------------------------------------------------
// Vista: Historial
// ---------------------------------------------------------------------------

function TrasladosHistorial({ onDetalle }: { onDetalle: (id: number) => void }) {
  const [direccion, setDireccion] = useState<Direccion>('todos');
  const rol = toRol(direccion);

  const { pagina, loading, error, paginaActual, irA, recargar } = usePagina(
    (p, s) => trasladoService.listar(p, s, rol, true),
    10,
    [rol],
  );

  const rows = pagina?.contenido ?? [];
  const columns = useColumns(onDetalle);

  if (loading && !pagina) return <Spinner />;
  if (error) return <ErrorState message={error} onRetry={recargar} />;

  return (
    <div className="space-y-4">
      <FiltroDireccion valor={direccion} onChange={setDireccion} />
      {rows.length === 0 ? (
        <Card>
          <div className="p-6">
            <EmptyState
              title={
                direccion === 'todos' ? 'Sin historial'
                : direccion === 'enviados' ? 'No hay traslados enviados por usted en el historial'
                : 'No hay traslados recibidos para usted en el historial'
              }
              description={
                direccion === 'todos'
                  ? 'Aún no hay traslados completados ni anulados.'
                  : 'Cambie el filtro para ver otros traslados.'
              }
            />
          </div>
        </Card>
      ) : (
        <Card>
          <div className="p-4">
            <Table columns={columns} rows={rows} keyFor={(t) => t.id} />
            {pagina && (
              <Paginador
                paginaActual={paginaActual}
                totalPaginas={pagina.totalPaginas}
                total={pagina.total}
                tamano={pagina.tamano}
                onIr={irA}
                loading={loading}
              />
            )}
          </div>
        </Card>
      )}
    </div>
  );
}

// ---------------------------------------------------------------------------
// Columnas
// ---------------------------------------------------------------------------

function useColumns(onDetalle: (id: number) => void): Column<Traslado>[] {
  return [
    { header: 'N°', cell: (t) => oGuion(t.numero) },
    { header: 'Fecha', cell: (t) => formatearFecha(t.fechaSolicitud) },
    { header: 'Origen', cell: (t) => <span className="font-medium text-ink-900">{t.origenNombre}</span> },
    { header: 'Destino', cell: (t) => <span className="text-ink-600">{t.destinoNombre}</span> },
    { header: 'Bienes', cell: (t) => t.items.length, className: 'text-center' },
    { header: 'Estado', cell: (t) => <BadgeEstadoTraslado estado={t.estado} /> },
    {
      header: '',
      className: 'text-right',
      cell: (t) => (
        <Button variant="outline" size="sm" onClick={() => onDetalle(t.id)}>
          Detalle
        </Button>
      ),
    },
  ];
}

// ---------------------------------------------------------------------------
// Tab button
// ---------------------------------------------------------------------------

function TabBtn({ activo, onClick, children }: {
  activo: boolean; onClick: () => void; children: React.ReactNode;
}) {
  return (
    <button
      onClick={onClick}
      className={`border-b-2 px-5 py-3 text-base font-semibold transition-colors ${
        activo ? 'border-udea-600 text-udea-700' : 'border-transparent text-ink-500 hover:text-ink-800'
      }`}
    >
      {children}
    </button>
  );
}
