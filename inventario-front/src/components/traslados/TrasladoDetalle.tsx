import { useState } from 'react';
import { Modal } from '../ui/Modal';
import { Button } from '../ui/Button';
import { Table, type Column } from '../ui/Table';
import { BadgeEstadoTraslado } from '../ui/Badge';
import { Spinner, ErrorState } from '../ui/States';
import { useToast } from '../ui/toast';
import { useAsync } from '../../hooks/useAsync';
import { trasladoService } from '../../services/trasladoService';
import { getErrorMessage } from '../../services/api';
import type { Traslado, TrasladoItem } from '../../types';
import { formatearFecha, formatearFechaHora, oGuion } from '../../utils/format';

interface Props {
  trasladoId: number;
  onClose: () => void;
  onCambio: () => void;
}

export function TrasladoDetalle({ trasladoId, onClose, onCambio }: Props) {
  const toast = useToast();
  const { data, loading, error, reload } = useAsync(
    () => trasladoService.obtener(trasladoId),
    [trasladoId],
  );
  const [descargando, setDescargando] = useState(false);
  const [enviando, setEnviando] = useState(false);

  const descargar = async () => {
    setDescargando(true);
    try {
      await trasladoService.descargarDocumento(trasladoId);
      toast.success('Documento descargado.');
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setDescargando(false);
    }
  };

  const enviar = async () => {
    setEnviando(true);
    try {
      await trasladoService.enviar(trasladoId);
      toast.success('Traslado enviado al responsable destino.');
      reload();
      onCambio();
    } catch (err) {
      toast.error(getErrorMessage(err));
    } finally {
      setEnviando(false);
    }
  };

  const columns: Column<TrasladoItem>[] = [
    {
      header: 'Código activo',
      cell: (i) => <span className="font-mono text-sm whitespace-nowrap">{i.codigoActivo}</span>,
    },
    { header: 'Inventario', cell: (i) => oGuion(i.numeroInventario) },
    { header: 'Descripción', cell: (i) => oGuion(i.descripcion) },
    { header: 'Cant.', cell: (i) => i.cantidad, className: 'text-center' },
  ];

  const puedeEnviar = data?.estado === 'BORRADOR' || data?.estado === 'ENVIADO';
  const esOrigen = data?.rol === 'ORIGEN';

  return (
    <Modal
      open
      title={data ? `Traslado ${oGuion(data.numero)}` : 'Traslado'}
      onClose={onClose}
      size="lg"
      footer={
        data && (
          <>
            <Button variant="outline" onClick={descargar} loading={descargando}>
              Descargar Excel
            </Button>
            {esOrigen && (
              <Button onClick={enviar} loading={enviando} disabled={!puedeEnviar}>
                {data.estado === 'ENVIADO' ? 'Reenviar por correo' : 'Enviar por correo'}
              </Button>
            )}
          </>
        )
      }
    >
      {loading ? (
        <Spinner />
      ) : error ? (
        <ErrorState message={error} onRetry={reload} />
      ) : data ? (
        <div className="space-y-5">
          <GuiaTraslado traslado={data} />

          <div className="flex items-center justify-between">
            <BadgeEstadoTraslado estado={data.estado} />
            <span className="text-base text-ink-500">
              Fecha: {formatearFecha(data.fechaSolicitud)}
            </span>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <ParteCard
              titulo="Origen (entrega)"
              nombre={data.origenNombre}
              cedula={data.origenCedula}
            />
            <ParteCard
              titulo="Destino (recibe)"
              nombre={data.destinoNombre}
              cedula={data.destinoCedula}
            />
          </div>

          <div className="grid grid-cols-2 gap-3 text-base">
            <Dato label="Enviado" valor={formatearFechaHora(data.enviadoAt)} />
            <Dato label="Completado" valor={formatearFechaHora(data.completadoAt)} />
          </div>

          <div>
            <h3 className="mb-2 text-lg font-semibold text-ink-700">
              Bienes ({data.items.length})
            </h3>
            <div>
              <Table
                columns={columns}
                rows={data.items}
                keyFor={(_, i) => i}
              />
            </div>
          </div>
        </div>
      ) : null}
    </Modal>
  );
}

function GuiaTraslado({ traslado }: { traslado: Traslado }) {
  const { rol, estado } = traslado;

  if (rol === 'ORIGEN') {
    const guia = {
      BORRADOR: {
        titulo: 'Usted generó este traslado',
        texto: 'Aún no ha enviado el documento. Cuando lo envíe, la persona destino lo recibirá por correo y deberá confirmarlo cargando el Excel de su inventario.',
        tono: 'amber' as const,
      },
      ENVIADO: {
        titulo: 'Usted envió este traslado',
        texto: 'La persona destino ya recibió el documento por correo. Le toca a ella confirmarlo cargando su inventario; cuando lo haga, el traslado se completará y los bienes dejarán de estar a su cargo.',
        tono: 'amber' as const,
      },
      COMPLETADO: {
        titulo: 'Traslado completado',
        texto: 'La persona destino confirmó los bienes y la propiedad ya fue reasignada. Este traslado quedó cerrado.',
        tono: 'green' as const,
      },
      ANULADO: {
        titulo: 'Este traslado se anuló',
        texto: 'Los bienes siguen a su cargo. Si necesita entregarlos, puede crear un nuevo traslado.',
        tono: 'red' as const,
      },
    }[estado];

    return <BannerGuia titulo={guia.titulo} texto={guia.texto} tono={guia.tono} />;
  }

  if (rol === 'DESTINO') {
    const guia = {
      BORRADOR: {
        titulo: 'Le enviaron este traslado',
        texto: 'Usted es quien recibe los bienes. Para confirmarlo, vaya a la sección “Cargar inventario” y suba el Excel con sus bienes: el sistema cruzará la información y completará el traslado automáticamente.',
        tono: 'amber' as const,
      },
      ENVIADO: {
        titulo: 'Le enviaron este traslado: debe confirmarlo',
        texto: 'Para recibir los bienes, cargue el Excel de su inventario en la sección “Cargar inventario”. El sistema hará el cruce y, si todo coincide, el traslado se completará solo.',
        tono: 'amber' as const,
      },
      COMPLETADO: {
        titulo: 'Ya recibió estos bienes',
        texto: 'Este traslado está completado: usted confirmó los bienes y ahora están a su cargo.',
        tono: 'green' as const,
      },
      ANULADO: {
        titulo: 'Este traslado se anuló',
        texto: 'La persona que lo envió lo canceló antes de que usted lo confirmara. No debe hacer nada.',
        tono: 'red' as const,
      },
    }[estado];

    return <BannerGuia titulo={guia.titulo} texto={guia.texto} tono={guia.tono} />;
  }

  return null;
}

function BannerGuia({
  titulo,
  texto,
  tono,
}: {
  titulo: string;
  texto: string;
  tono: 'amber' | 'green' | 'red';
}) {
  const clases = {
    amber: 'border-amber-200 bg-amber-50 text-amber-900',
    green: 'border-udea-200 bg-udea-50 text-udea-800',
    red: 'border-red-200 bg-red-50 text-red-800',
  }[tono];

  return (
    <div className={`rounded-lg border px-5 py-4 ${clases}`}>
      <p className="text-base font-semibold">{titulo}</p>
      <p className="mt-1 text-sm leading-relaxed">{texto}</p>
    </div>
  );
}

function ParteCard({
  titulo,
  nombre,
  cedula,
}: {
  titulo: string;
  nombre: string;
  cedula: string;
}) {
  return (
    <div className="rounded-lg border border-ink-200 bg-ink-50 p-4">
      <p className="text-sm font-semibold uppercase tracking-wide text-ink-400">
        {titulo}
      </p>
      <p className="mt-1 text-lg font-semibold text-ink-900">{nombre}</p>
      <p className="text-sm text-ink-500">Cédula {cedula}</p>
    </div>
  );
}

function Dato({ label, valor }: { label: string; valor: string }) {
  return (
    <div>
      <p className="text-sm text-ink-400">{label}</p>
      <p className="text-ink-800">{valor}</p>
    </div>
  );
}
