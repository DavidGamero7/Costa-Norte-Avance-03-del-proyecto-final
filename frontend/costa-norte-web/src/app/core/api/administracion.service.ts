import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_URL } from '../config/api.config';
import {
  Categoria,
  ArqueoCaja,
  Auditoria,
  CierreCaja,
  MovimientoCaja,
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
  crearMozo(body: Omit<Mozo, 'id'> & { codigo: string; telefono?: string }) {
    return this.http.post<Mozo>(`${API_URL}/api/mozos`, body);
  }
  productos() {
    return this.http.get<Producto[]>(`${API_URL}/api/productos`);
  }
  crearProducto(body: object) {
    return this.http.post<Producto>(`${API_URL}/api/productos`, body);
  }
  cierres() {
    return this.http.get<CierreCaja[]>(`${API_URL}/api/cierre-caja`);
  }
  cajaActual() {
    return this.http.get<CierreCaja | null>(`${API_URL}/api/cierre-caja/actual`);
  }
  abrirCaja(montoInicial: number, observaciones: string) {
    return this.http.post<CierreCaja>(`${API_URL}/api/cierre-caja/abrir`, {
      montoInicial,
      observaciones,
    });
  }
  cerrarCaja(id: number, montoFinal: number, observaciones: string) {
    return this.http.post<CierreCaja>(`${API_URL}/api/cierre-caja/${id}/cerrar`, {
      montoFinal,
      observaciones,
    });
  }
  movimientos() {
    return this.http.get<MovimientoCaja[]>(`${API_URL}/api/movimientos-caja`);
  }
  crearMovimiento(body: object) {
    return this.http.post<MovimientoCaja>(`${API_URL}/api/movimientos-caja`, body);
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
