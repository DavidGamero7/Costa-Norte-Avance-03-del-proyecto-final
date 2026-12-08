import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from './auth.service';
import { API_URL } from '../config/api.config';

export function requiereAcceso(url: string) {
  const api = `${API_URL}/api/`;
  return url.startsWith(api) && url !== api + 'users/login' && !url.startsWith(api + 'sesion/');
}

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const token = inject(AuthService).session()?.token;
  return next(token && requiereAcceso(request.url)
    ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : request);
};
