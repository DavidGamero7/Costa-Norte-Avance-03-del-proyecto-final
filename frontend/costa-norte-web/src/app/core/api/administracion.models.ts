export interface Categoria {
  id: number;
  nombre: string;
  descripcion?: string;
  activo?: boolean;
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
export interface MovimientoCaja {
  id: number;
  tipoMovimiento: 'INGRESO' | 'EGRESO';
  monto: number;
  motivo: string;
  metodoPago: string;
  fechaHora: string;
  usuarioResponsable: string;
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
