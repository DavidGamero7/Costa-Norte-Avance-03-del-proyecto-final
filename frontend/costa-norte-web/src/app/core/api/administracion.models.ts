export interface Categoria {
  id: number;
  nombre: string;
  descripcion?: string;
  activo?: boolean;
}
export interface MozoCreateRequest {
  nombre: string;
  apellido: string;
  codigo: string;
  telefono?: string;
  activo: boolean;
}
export interface ProductoCreateRequest {
  nombre: string;
  descripcion?: string;
  precio: number;
  stock: number;
  disponible: boolean;
  imagenUrl?: string | null;
  categoria: { id: number };
}
export interface AperturaCajaRequest {
  montoInicial: number;
  observaciones: string;
}
export interface CierreCajaRequest {
  montoFinal: number;
  observaciones: string;
}
export interface MovimientoCajaRequest {
  tipoMovimiento: 'INGRESO' | 'EGRESO';
  monto: number;
  motivo: string;
  metodoPago: 'EFECTIVO';
}
export interface CierreCaja {
  id: number;
  fechaApertura: string;
  fechaCierre?: string;
  montoInicial: number;
  montoFinal?: number;
  totalVentas: number;
  totalEfectivo: number;
  totalTarjeta: number;
  totalOtros: number;
  estado: 'ABIERTA' | 'CERRADA';
  usuarioResponsable: string;
  observaciones?: string;
}
export interface ApunteCaja {
  id: number;
  turno: number;
  tipo: 'VENTA' | 'INGRESO' | 'EGRESO';
  concepto: string;
  medio: string | null;
  monto: number;
  fechaHora: string | null;
  responsable: string | null;
}
export interface ArqueoCaja {
  cierreCajaId: number;
  montoInicial: number;
  ventasEfectivo: number;
  ventasTarjeta: number;
  ventasOtros: number;
  ingresosEfectivo: number;
  egresosEfectivo: number;
  montoEsperado: number;
  montoContado?: number;
  diferencia?: number;
}
export interface Usuario {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  edad?: number;
  roles: string[];
}
export interface Auditoria {
  id: number;
  usuario: string;
  accion: string;
  modulo: string;
  detalles: string;
  fechaHora: string;
}
