import { Routes } from '@angular/router';
import { FeaturePlaceholderComponent } from '../../shared/components/feature-placeholder/feature-placeholder.component';

export const OPERACION_ROUTES: Routes = [
  {
    path: 'carta-pedido',
    component: FeaturePlaceholderComponent,
    data: { title: 'Carta y nueva comanda' },
  },
  { path: 'mesas', component: FeaturePlaceholderComponent, data: { title: 'Salón y mesas' } },
  { path: 'pedidos', component: FeaturePlaceholderComponent, data: { title: 'Pedidos y cocina' } },
  { path: 'clientes', component: FeaturePlaceholderComponent, data: { title: 'Clientes' } },
];
