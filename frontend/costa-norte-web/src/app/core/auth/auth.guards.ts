import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = (_, state) => {
  const auth = inject(AuthService);
  return auth.isAuthenticated()
    ? true
    : inject(Router).createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
};

export const roleGuard: CanActivateFn = (route) => {
  const acceptedRoles = (route.data?.['roles'] as string[] | undefined) ?? [];
  return acceptedRoles.length === 0 || inject(AuthService).hasAnyRole(acceptedRoles)
    ? true
    : inject(Router).createUrlTree(['/acceso-restringido']);
};

export const guestGuard: CanActivateFn = () =>
  inject(AuthService).isAuthenticated()
    ? inject(Router).createUrlTree(['/operacion/carta-pedido'])
    : true;
