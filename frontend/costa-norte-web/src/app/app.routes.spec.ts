import { routes } from './app.routes';

describe('Rutas principales', () => {
  it('protege administración exclusivamente para administradores', () => {
    const administracion = routes.find((route) => route.path === 'administracion');
    expect(administracion?.data?.['roles']).toEqual(['ROLE_ADMIN']);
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
