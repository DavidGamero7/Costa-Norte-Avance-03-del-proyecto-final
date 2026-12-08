import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, switchMap, throwError } from 'rxjs';
import { AuthService } from './auth.service';
import { requiereAcceso } from './auth.interceptor';

function vencido(token: string): boolean {
  try {
    const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(payload)).exp * 1000 <= Date.now();
  } catch {
    return false;
  }
}

export const sessionErrorInterceptor: HttpInterceptorFn = (request, next) => {
  if (!requiereAcceso(request.url)) return next(request);
  const auth = inject(AuthService);
  const router = inject(Router);
  const origen = auth.session();
  if (!origen) return next(request);

  const volverAlLogin = () => {
    if (auth.session() !== origen) return;
    auth.limpiar();
    void router.navigate(['/login'], { queryParams: { expired: 'true', returnUrl: router.url } });
  };
  const renovarYContinuar = () => auth.renovar(origen).pipe(
    catchError(error => {
      if (error instanceof HttpErrorResponse && (error.status === 401 || error.status === 403)) volverAlLogin();
      return throwError(() => error);
    }),
    switchMap(sesion => next(request.clone({ setHeaders: { Authorization: 'Bearer ' + sesion.token } }))),
  );

  if (origen.sesionId && vencido(origen.token)) return renovarYContinuar();
  return next(request).pipe(catchError(error => {
    if (error instanceof HttpErrorResponse && error.status === 401) {
      if (!origen.sesionId) volverAlLogin();
      else if (error.headers.get('WWW-Authenticate')?.startsWith('Bearer')) return renovarYContinuar();
    }
    return throwError(() => error);
  }));
};
