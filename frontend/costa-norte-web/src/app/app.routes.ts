import { Routes } from '@angular/router';
import { AppShellComponent } from './core/layout/app-shell/app-shell.component';
import { authGuard, roleGuard } from './core/auth/auth.guards';
import { AccessDeniedPageComponent } from './features/auth/pages/access-denied-page.component';

export const routes: Routes = [
  {
    path: 'login',
    loadChildren: () => import('./features/auth/auth.routes').then((routes) => routes.AUTH_ROUTES),
  },
  {
    path: 'operacion',
    component: AppShellComponent,
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ROLE_ADMIN', 'ROLE_MOZO', 'ROLE_CAJA', 'ROLE_USER'] },
    loadChildren: () =>
      import('./features/operacion/operacion.routes').then((routes) => routes.OPERACION_ROUTES),
  },
  {
    path: 'administracion',
    component: AppShellComponent,
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ROLE_ADMIN', 'ROLE_CAJA'] },
    loadChildren: () =>
      import('./features/administracion/administracion.routes').then(
        (routes) => routes.ADMINISTRACION_ROUTES,
      ),
  },
  { path: 'acceso-restringido', component: AccessDeniedPageComponent, canActivate: [authGuard] },
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  { path: '**', redirectTo: 'login' },
];
