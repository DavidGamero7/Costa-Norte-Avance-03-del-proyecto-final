export interface Producto {
  id: number;
  nombre: string;
  descripcion?: string;
  precio: number;
  stock: number;
  disponible: boolean;
  imagenUrl?: string;
  categoria?: { id: number; nombre: string };
}
export interface Mesa {
  id: number;
  numero: string;
  capacidad: number;
  ubicacion: string;
  estado: 'LIBRE' | 'OCUPADA' | 'RESERVADA' | 'MANTENIMIENTO';
}
export interface Mozo {
  id: number;
  nombre: string;
  apellido: string;
  codigo?: string;
  telefono?: string;
  activo: boolean;
}
export interface Cliente {
  id: number;
  nombre: string;
  tipoDocumento?: string;
  numeroDocumento?: string;
  telefono?: string;
  email?: string;
  direccion?: string;
}
export interface PedidoDetalle {
  producto: Producto;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
  notas?: string;
}
export interface Pedido {
  id: number;
  numeroPedido: string;
  tipoPedido: 'COMEDOR' | 'LLEVAR' | 'DELIVERY';
  estado: string;
  total: number;
  mesa?: Mesa;
  mozo?: Mozo;
  cliente?: string;
  detalles: PedidoDetalle[];
  fechaHora: string;
  metodoPago?: string;
}
export interface PedidoRequest {
  tipoPedido: string;
  mesa: { id: number } | null;
  mozo: { id: number };
  cliente: string | null;
  detalles: Array<{ producto: { id: number }; cantidad: number; notas?: string }>;
}
