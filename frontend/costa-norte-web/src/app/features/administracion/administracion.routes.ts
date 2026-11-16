import { Routes } from '@angular/router';
import { AdministracionPageComponent } from './pages/administracion-page.component';

export const ADMINISTRACION_ROUTES: Routes = [
  { path: 'personal', component: AdministracionPageComponent, data: { screen: 'personal' } },
  {
    path: 'productos',
    component: AdministracionPageComponent,
    data: { screen: 'productos' },
  },
  { path: 'caja', component: AdministracionPageComponent, data: { screen: 'caja' } },
  {
    path: 'usuarios',
    component: AdministracionPageComponent,
    data: { screen: 'usuarios' },
  },
];
