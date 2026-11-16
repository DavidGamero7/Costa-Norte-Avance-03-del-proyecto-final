import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_URL } from '../config/api.config';
import { Cliente, Mesa, Mozo, Pedido, PedidoRequest, Producto } from './operacion.models';

@Injectable({ providedIn: 'root' })
export class OperacionService {
  constructor(private readonly http: HttpClient) {}
  productos() {
    return this.http.get<Producto[]>(`${API_URL}/api/productos`);
  }
  mesas() {
    return this.http.get<Mesa[]>(`${API_URL}/api/mesas`);
  }
  mozos() {
    return this.http.get<Mozo[]>(`${API_URL}/api/mozos`);
  }
  clientes() {
    return this.http.get<Cliente[]>(`${API_URL}/api/clientes`);
  }
  pedidos() {
    return this.http.get<Pedido[]>(`${API_URL}/api/pedidos`);
  }
  crearPedido(body: PedidoRequest) {
    return this.http.post<Pedido>(`${API_URL}/api/pedidos`, body);
  }
  estadoPedido(id: number, estado: string, metodoPago?: string) {
    return this.http.patch<Pedido>(`${API_URL}/api/pedidos/${id}/estado`, null, {
      params: metodoPago ? { estado, metodoPago } : { estado },
    });
  }
  estadoMesa(id: number, estado: string) {
    return this.http.patch<Mesa>(`${API_URL}/api/mesas/${id}/estado`, null, { params: { estado } });
  }
  crearCliente(body: Omit<Cliente, 'id'>) {
    return this.http.post<Cliente>(`${API_URL}/api/clientes`, body);
  }
}
