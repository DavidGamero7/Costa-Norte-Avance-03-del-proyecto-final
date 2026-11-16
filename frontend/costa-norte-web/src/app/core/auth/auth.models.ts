export interface LoginCredentials {
  user: string;
  password: string;
}

export interface AuthResponse {
  user: string;
  token: string;
  roles: string[];
}

export interface UserSession {
  email: string;
  token: string;
  roles: string[];
}
