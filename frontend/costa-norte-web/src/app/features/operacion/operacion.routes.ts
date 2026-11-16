import { Routes } from '@angular/router';
import { OperacionPageComponent } from './pages/operacion-page.component';

export const OPERACION_ROUTES: Routes = [
  {
    path: 'carta-pedido',
    component: OperacionPageComponent,
    data: { screen: 'carta' },
  },
  { path: 'mesas', component: OperacionPageComponent, data: { screen: 'mesas' } },
  { path: 'pedidos', component: OperacionPageComponent, data: { screen: 'pedidos' } },
  { path: 'clientes', component: OperacionPageComponent, data: { screen: 'clientes' } },
];
