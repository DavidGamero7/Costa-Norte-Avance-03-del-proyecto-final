import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AuthService } from './auth.service';
import { authInterceptor } from './auth.interceptor';
import { sessionErrorInterceptor } from './session-error.interceptor';

describe('Continuidad de la sesión en el turno', () => {
  let api: HttpClient, http: HttpTestingController, auth: AuthService;
  const tokenConFecha = (fecha: number) => 'prueba.' + btoa(JSON.stringify({ exp: fecha })) + '.prueba';
  const respuesta = (token: string) => ({ user: 'mozo', roles: ['ROLE_MOZO'], token, sesionId: 'turno-de-prueba' });

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [
      provideHttpClient(withInterceptors([authInterceptor, sessionErrorInterceptor])),
      provideHttpClientTesting(), provideRouter([]),
    ] });
    api = TestBed.inject(HttpClient);
    http = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);
    auth.login({ user: 'mozo', password: 'prueba' }).subscribe();
    http.expectOne('/api/users/login').flush(respuesta(tokenConFecha(1)));
  });
  afterEach(() => { http.verify(); auth.limpiar(); });

  it('renueva una sola vez para las consultas y la comanda pendientes', () => {
    api.get('/api/productos').subscribe();
    api.post('/api/pedidos', { mesa: 1 }).subscribe();
    http.expectNone('/api/pedidos');
    const nuevo = tokenConFecha(Math.floor(Date.now() / 1000) + 600);
    http.expectOne('/api/sesion/renovar').flush(respuesta(nuevo));
    for (const ruta of ['/api/productos', '/api/pedidos']) {
      const peticion = http.expectOne(ruta);
      expect(peticion.request.headers.get('Authorization')).toBe('Bearer ' + nuevo);
      peticion.flush({});
    }
  });

  it('conserva el turno si la renovación falla por una interrupción temporal', () => {
    const antes = auth.session();
    api.get('/api/mesas').subscribe({ error: () => {} });
    http.expectOne('/api/sesion/renovar').flush({}, { status: 503, statusText: 'No disponible' });
    expect(auth.session()).toBe(antes);
    http.expectNone('/api/mesas');
  });
});
