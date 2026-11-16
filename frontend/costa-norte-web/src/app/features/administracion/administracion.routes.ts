import { Routes } from '@angular/router';
import { FeaturePlaceholderComponent } from '../../shared/components/feature-placeholder/feature-placeholder.component';

export const ADMINISTRACION_ROUTES: Routes = [
  { path: 'personal', component: FeaturePlaceholderComponent, data: { title: 'Mozos y personal' } },
  {
    path: 'productos',
    component: FeaturePlaceholderComponent,
    data: { title: 'Productos y categorías' },
  },
  { path: 'caja', component: FeaturePlaceholderComponent, data: { title: 'Caja y movimientos' } },
  {
    path: 'usuarios',
    component: FeaturePlaceholderComponent,
    data: { title: 'Usuarios y actividad' },
  },
];
