/**
 * Tipos del dominio, alineados con los DTO del backend (com.udea.inventario.dto).
 */

export type EstadoBien =
  | 'ACTIVO'
  | 'EN_TRASLADO'
  | 'TRASLADADO'
  | 'REINTEGRADO'
  | 'DADO_DE_BAJA';

export type EstadoTraslado = 'BORRADOR' | 'ENVIADO' | 'COMPLETADO' | 'ANULADO';

export type EstadoReclamacion = 'PENDIENTE' | 'ATENDIDA' | 'RECHAZADA';

export type EstadoReintegro = 'PENDIENTE_TICKET' | 'REINTEGRADO' | 'ANULADO';

export interface Responsable {
  id: number;
  cedula: string;
  codigoEmpleado: string | null;
  nombre: string;
  correo: string | null;
  facultad: string | null;
  departamento: string | null;
  dependencia: string | null;
  centroCosto: string | null;
  ubicacion: string | null;
}

export interface Bien {
  id: number;
  codigoActivo: string;
  numeroInventario: string | null;
  descripcion: string | null;
  marca: string | null;
  serial: string | null;
  ubicacion: string | null;
  centroCosto: string | null;
  estado: EstadoBien;
  responsableActualId: number | null;
  responsableActualNombre: string | null;
  tenedorNombre: string | null;
  tenedorUbicacion: string | null;
  notificadoPorMi: boolean;
}

export interface TrasladoCompletado {
  trasladoId: number;
  numero: string | null;
  origen: string;
  destino: string;
  bienesTransferidos: number;
}

/** Par candidato en un cruce aproximado: ítem del traslado vs bien del Excel. */
export interface ParCandidato {
  itemTrasladoId: number;
  codigoActivoTraslado: string;
  numeroInventarioTraslado: string | null;
  descripcionTraslado: string | null;
  codigoActivoExcel: string;
  numeroInventarioExcel: string | null;
  descripcionExcel: string | null;
  similitudCodigo: number;
  similitudInventario: number;
}

/** Traslado con posibles coincidencias aproximadas que requieren confirmación manual. */
export interface CandidatoCruce {
  trasladoId: number;
  numero: string | null;
  origen: string;
  destino: string;
  pares: ParCandidato[];
}

export interface CargaInventarioResult {
  responsable: Responsable;
  totalLeidos: number;
  nuevos: number;
  actualizados: number;
  trasladosCompletados: TrasladoCompletado[];
  candidatosCruce: CandidatoCruce[];
}

export interface TrasladoItem {
  codigoActivo: string;
  numeroInventario: string | null;
  descripcion: string | null;
  cantidad: number;
}

export interface Traslado {
  id: number;
  numero: string | null;
  fechaSolicitud: string;
  estado: EstadoTraslado;
  origenNombre: string;
  origenCedula: string;
  destinoNombre: string;
  destinoCedula: string;
  enviadoAt: string | null;
  completadoAt: string | null;
  rol: 'ORIGEN' | 'DESTINO' | null;
  items: TrasladoItem[];
}

export interface CrearTrasladoRequest {
  numero?: string | null;
  fecha?: string | null;
  responsableDestinoId?: number | null;
  correoDestino?: string | null;
  destinoManual?: DestinoManual | null;
  numerosInventario: string[];
}

export interface DestinoManual {
  nombre: string;
  cedula?: string | null;
  correo?: string | null;
  facultad?: string | null;
  departamento?: string | null;
  ubicacion?: string | null;
  centroCosto?: string | null;
}

export interface CrearReintegroRequest {
  fecha?: string | null;
  telefono?: string | null;
  ubicacionFisica?: string | null;
  numerosInventario: string[];
}

export interface ReintegroItem {
  codigoActivo: string;
  numeroInventario: string | null;
  descripcion: string | null;
  marca: string | null;
  serial: string | null;
  ubicacion: string | null;
}

export interface Reintegro {
  id: number;
  fechaSolicitud: string;
  estado: EstadoReintegro;
  numeroTicket: string | null;
  telefono: string | null;
  ubicacionFisica: string | null;
  formalizadoAt: string | null;
  createdAt: string;
  items: ReintegroItem[];
}

export interface RegistrarTicketRequest {
  numeroTicket: string;
}

export interface ActualizarContactoRequest {
  correo?: string | null;
  ubicacion?: string | null;
}

export interface ReclamacionItem {
  codigoActivo: string;
  numeroInventario: string | null;
  descripcion: string | null;
}

export interface Reclamacion {
  id: number;
  origenNombre: string;
  origenCedula: string | null;
  reclamanteNombre: string;
  reclamanteCedula: string | null;
  reclamanteCorreo: string | null;
  reclamanteUbicacion: string | null;
  observaciones: string | null;
  estado: EstadoReclamacion;
  trasladoId: number | null;
  createdAt: string;
  atendidaAt: string | null;
  items: ReclamacionItem[];
}

export interface CrearReclamacionRequest {
  responsableOrigenId: number;
  observaciones?: string | null;
  numerosInventario: string[];
}

export interface AvisoReintegro {
  id: number;
  destinoNombre: string;
  destinoCedula: string | null;
  reportanteNombre: string;
  observaciones: string | null;
  estado: 'PENDIENTE' | 'ATENDIDO' | 'RECHAZADO';
  reintegroId: number | null;
  createdAt: string;
  atendidoAt: string | null;
  items: AvisoReintegroItem[];
}

export interface AvisoReintegroItem {
  codigoActivo: string;
  numeroInventario: string | null;
  descripcion: string | null;
}

export interface CrearAvisoReintegroRequest {
  responsableDestinoId: number;
  observaciones?: string | null;
  numerosInventario: string[];
}

/** Motivo del cambio de custodia de un bien. */
export type MotivoCustodia = 'CARGA_INICIAL' | 'TRASLADO' | 'REINTEGRO';

/** Un evento en la línea de tiempo de custodia de un bien. */
export interface EventoCustodia {
  tipo: MotivoCustodia;
  fecha: string;
  responsableAnterior: string | null;
  responsableNuevo: string;
  documentoReferencia: string | null;
  observaciones: string | null;
}

/** Historial completo de custodia de un bien. */
export interface HistorialBien {
  bien: {
    id: number;
    codigoActivo: string;
    numeroInventario: string | null;
    descripcion: string | null;
    marca: string | null;
    serial: string | null;
    estado: EstadoBien;
    responsableActualNombre: string | null;
  };
  eventos: EventoCustodia[];
}

/** Respuesta paginada genérica del backend. */
export interface Pagina<T> {
  contenido: T[];
  pagina: number;
  tamano: number;
  total: number;
  totalPaginas: number;
  primera: boolean;
  ultima: boolean;
}

export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  details: string[];
}

export interface Usuario {
  id: number;
  correo: string;
  nombres: string;
  apellidos: string;
  responsableId: number;
}

export interface AuthResponse {
  token: string;
  tipo: string;
  usuario: Usuario;
}

export interface LoginRequest {
  correo: string;
  password: string;
}

export interface RegisterRequest {
  correo: string;
  password: string;
  nombres: string;
  apellidos: string;
  facultad: string;
  departamento: string;
}
