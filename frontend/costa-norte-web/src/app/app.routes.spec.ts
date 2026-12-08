import { routes } from './app.routes';
import { ADMINISTRACION_ROUTES } from './features/administracion/administracion.routes';
import { roleGuard } from './core/auth/auth.guards';

describe('Rutas principales', () => {
  it('admite caja y protege las demás pantallas administrativas', () => {
    const administracion = routes.find((route) => route.path === 'administracion');
    expect(administracion?.data?.['roles']).toEqual(['ROLE_ADMIN', 'ROLE_CAJA']);
    for (const child of ADMINISTRACION_ROUTES.filter(r => r.path !== 'caja')) {
      expect(child.data?.['roles']).toEqual(['ROLE_ADMIN']);
      expect(child.canActivate).toContain(roleGuard);
    }
  });

  it('permite los perfiles operativos definidos en operación', () => {
    const operacion = routes.find((route) => route.path === 'operacion');
    expect(operacion?.data?.['roles']).toEqual([
      'ROLE_ADMIN',
      'ROLE_MOZO',
      'ROLE_CAJA',
      'ROLE_USER',
    ]);
  });
});
