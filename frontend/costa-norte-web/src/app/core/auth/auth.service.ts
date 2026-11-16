import { Injectable, computed, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { map, tap } from 'rxjs';
import { API_URL } from '../config/api.config';
import { AuthResponse, LoginCredentials, UserSession } from './auth.models';

const SESSION_KEY = 'costa_norte_session_v1';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly sessionState = signal<UserSession | null>(this.readSession());
  readonly session = this.sessionState.asReadonly();
  readonly isAuthenticated = computed(() => this.sessionState() !== null);

  constructor(private readonly http: HttpClient) {}

  login(credentials: LoginCredentials) {
    return this.http.post<AuthResponse>(`${API_URL}/api/users/login`, credentials).pipe(
      map((response) => this.toSession(response)),
      tap((session) => this.persist(session)),
    );
  }

  logout() {
    sessionStorage.removeItem(SESSION_KEY);
    this.sessionState.set(null);
  }

  hasAnyRole(roles: string[]) {
    const currentRoles = this.sessionState()?.roles ?? [];
    return roles.some((role) => currentRoles.includes(role));
  }

  private toSession(response: AuthResponse): UserSession {
    return {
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
