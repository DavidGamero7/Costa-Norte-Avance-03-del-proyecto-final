import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: 'login',
    loadChildren: () => import('./features/auth/auth.routes').then((routes) => routes.AUTH_ROUTES),
  },
  {
    path: 'operacion',
    loadChildren: () =>
      import('./features/operacion/operacion.routes').then((routes) => routes.OPERACION_ROUTES),
  },
  {
    path: 'administracion',
    loadChildren: () =>
      import('./features/administracion/administracion.routes').then(
        (routes) => routes.ADMINISTRACION_ROUTES,
      ),
  },
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  { path: '**', redirectTo: 'login' },
];
