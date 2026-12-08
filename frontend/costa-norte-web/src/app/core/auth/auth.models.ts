export interface LoginCredentials {
  user: string;
  password: string;
}

export interface AuthResponse {
  sesionId?: string | null;
  user: string;
  token: string;
  roles: string[];
}

export interface UserSession {
  sesionId?: string | null;
  email: string;
  token: string;
  roles: string[];
}
