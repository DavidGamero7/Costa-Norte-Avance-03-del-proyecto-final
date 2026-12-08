import { Injectable, computed, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, finalize, map, of, shareReplay, tap, throwError } from 'rxjs';
import { API_URL } from '../config/api.config';
import { AuthResponse, LoginCredentials, UserSession } from './auth.models';

const SESSION_KEY = 'costa_norte_session_v1';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly sessionState = signal<UserSession | null>(this.readSession());
  private pendiente?: { origen: UserSession; respuesta: Observable<UserSession> };
  readonly session = this.sessionState.asReadonly();
  readonly isAuthenticated = computed(() => this.sessionState() !== null);

  constructor(private readonly http: HttpClient) {}

  login(credentials: LoginCredentials) {
    return this.http.post<AuthResponse>(`${API_URL}/api/users/login`, credentials, {
      headers: { 'X-Costa-Norte-Sesion': 'web' },
    }).pipe(
      map((response) => this.toSession(response)),
      tap((session) => this.persist(session)),
    );
  }

  renovar(origen: UserSession): Observable<UserSession> {
    const actual = this.session();
    if (!actual || !origen.sesionId || actual.sesionId !== origen.sesionId) {
      return throwError(() => new Error('La sesión cambió.'));
    }
    if (actual !== origen) return of(actual);
    if (this.pendiente?.origen === origen) return this.pendiente.respuesta;
    const respuesta = this.http.post<AuthResponse>(`${API_URL}/api/sesion/renovar`, null, {
      headers: { 'X-Costa-Norte-Sesion': origen.sesionId },
    }).pipe(
      map(r => {
        if (this.session() !== origen || r.sesionId !== origen.sesionId) throw new Error('La sesión cambió.');
        const nueva = this.toSession(r);
        this.persist(nueva);
        return nueva;
      }),
      finalize(() => { if (this.pendiente?.origen === origen) this.pendiente = undefined; }),
      shareReplay({ bufferSize: 1, refCount: false }),
    );
    this.pendiente = { origen, respuesta };
    return respuesta;
  }

  logout() {
    const id = this.session()?.sesionId;
    this.limpiar();
    if (id) this.http.post(`${API_URL}/api/sesion/salir`, null, {
      headers: { 'X-Costa-Norte-Sesion': id },
    }).subscribe({ error: () => {} });
  }

  limpiar() {
    sessionStorage.removeItem(SESSION_KEY);
    this.sessionState.set(null);
  }

  hasAnyRole(roles: string[]) {
    const currentRoles = this.sessionState()?.roles ?? [];
    return roles.some((role) => currentRoles.includes(role));
  }

  private toSession(response: AuthResponse): UserSession {
    return {
      sesionId: response.sesionId,
      email: response.user,
      token: response.token.replace(/^Bearer\s+/i, ''),
      roles: response.roles ?? [],
    };
  }

  private persist(session: UserSession) {
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(session));
    this.sessionState.set(session);
  }

  private readSession(): UserSession | null {
    try {
      const stored = sessionStorage.getItem(SESSION_KEY);
      return stored ? (JSON.parse(stored) as UserSession) : null;
    } catch {
      return null;
    }
  }
}
