import { Routes } from '@angular/router';
import { roleGuard } from '../../core/auth/auth.guards';
import { AdministracionPageComponent } from './pages/administracion-page.component';

export const ADMINISTRACION_ROUTES: Routes = [
  { path: 'personal', canActivate: [roleGuard], component: AdministracionPageComponent, data: { screen: 'personal', roles: ['ROLE_ADMIN'] } },
  {
    path: 'productos',
    component: AdministracionPageComponent,
    canActivate: [roleGuard],
    data: { screen: 'productos', roles: ['ROLE_ADMIN'] },
  },
  { path: 'caja', component: AdministracionPageComponent, data: { screen: 'caja' } },
  {
    path: 'usuarios',
    component: AdministracionPageComponent,
    canActivate: [roleGuard],
    data: { screen: 'usuarios', roles: ['ROLE_ADMIN'] },
  },
];
