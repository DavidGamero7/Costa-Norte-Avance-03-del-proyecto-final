import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_URL } from '../config/api.config';
import {
  AperturaCajaRequest,
  Categoria,
  ArqueoCaja,
  Auditoria,
  CierreCaja,
  CierreCajaRequest,
  ApunteCaja,
  MovimientoCajaRequest,
  MozoCreateRequest,
  ProductoCreateRequest,
  Usuario,
} from './administracion.models';
import { Mozo, Producto } from './operacion.models';

@Injectable({ providedIn: 'root' })
export class AdministracionService {
  constructor(private readonly http: HttpClient) {}
  categorias() {
    return this.http.get<Categoria[]>(`${API_URL}/api/categorias`);
  }
  mozos() {
    return this.http.get<Mozo[]>(`${API_URL}/api/mozos?todos=true`);
  }
  crearMozo(body: MozoCreateRequest) {
    return this.http.post<Mozo>(`${API_URL}/api/mozos`, body);
  }
  productos() {
    return this.http.get<Producto[]>(`${API_URL}/api/productos`);
  }
  producto(id: number) {
    return this.http.get<Producto>(`${API_URL}/api/productos/${id}`);
  }
  editarProducto(id: number, cambios: FormData) {
    return this.http.put<Producto>(`${API_URL}/api/productos/${id}/edicion`, cambios);
  }
  crearProducto(body: ProductoCreateRequest) {
    return this.http.post<Producto>(`${API_URL}/api/productos`, body);
  }
  cierres() {
    return this.http.get<CierreCaja[]>(`${API_URL}/api/cierre-caja`);
  }
  cajaActual() {
    return this.http.get<CierreCaja | null>(`${API_URL}/api/cierre-caja/actual`);
  }
  abrirCaja(body: AperturaCajaRequest) {
    return this.http.post<CierreCaja>(`${API_URL}/api/cierre-caja/abrir`, body);
  }
  cerrarCaja(id: number, body: CierreCajaRequest) {
    return this.http.post<CierreCaja>(`${API_URL}/api/cierre-caja/${id}/cerrar`, body);
  }
  movimientosDeTurno(id: number) {
    return this.http.get<ApunteCaja[]>(`${API_URL}/api/cierre-caja/${id}/movimientos`);
  }
  reporteDiario(fecha: string) {
    return this.http.get<ApunteCaja[]>(`${API_URL}/api/cierre-caja/reporte`, { params: { fecha } });
  }
  crearMovimiento(body: MovimientoCajaRequest) {
    return this.http.post<unknown>(`${API_URL}/api/movimientos-caja`, body);
  }
  arqueo(id: number) {
    return this.http.get<ArqueoCaja>(`${API_URL}/api/cierre-caja/${id}/arqueo`);
  }
  usuarios() {
    return this.http.get<Usuario[]>(`${API_URL}/api/users`);
  }
  auditoria() {
    return this.http.get<Auditoria[]>(`${API_URL}/api/auditoria`);
  }
}
