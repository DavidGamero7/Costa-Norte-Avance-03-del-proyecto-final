import { HttpErrorResponse } from '@angular/common/http';
import { apiMessage } from './api-error';

describe('apiMessage', () => {
  it('muestra el mensaje controlado que entrega la API', () => {
    const error = new HttpErrorResponse({
      status: 409,
      error: { message: 'La caja ya está abierta.' },
    });
    expect(apiMessage(error, 'Error inesperado')).toBe('La caja ya está abierta.');
  });

  it('explica la falta de conexión sin revelar detalles técnicos', () => {
    const error = new HttpErrorResponse({ status: 0 });
    expect(apiMessage(error, 'Error inesperado')).toBe(
      'No se pudo conectar con el servidor de Costa Norte.',
    );
  });
});
