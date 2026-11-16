import { HttpErrorResponse } from '@angular/common/http';

export interface ApiError {
  status: number;
  message: string;
  fields?: Record<string, string>;
}

export function apiMessage(error: unknown, fallback: string) {
  if (error instanceof HttpErrorResponse) {
    const body = error.error as Partial<ApiError> | null;
    if (body?.message) return body.message;
    if (error.status === 0) return 'No se pudo conectar con el servidor de Costa Norte.';
  }
  return fallback;
}
