import { Injectable } from '@angular/core';
import jwt_decode from 'jwt-decode';
import { RoleUsuario } from '../../models/usuario/update.model';

const TOKEN_KEY = 'token';

interface TokenPayload {
  sub: string;
  userId: number;
  role?: string;
  motoboyId?: number;
  solicitanteId?: number;
  exp?: number;
  iat?: number;
}

@Injectable({
  providedIn: 'root',
})
export class TokenService {
  setToken(token: string) {
    console.log('Token salvo no localStorage');
    localStorage.setItem(TOKEN_KEY, token);
  }

  removeToken() {
    localStorage.removeItem(TOKEN_KEY);
  }

  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  hasToken(): boolean {
    return !!this.getToken();
  }

  getPayload(): TokenPayload | null {
    const token = this.getToken();
    if (!token) return null;

    try {
      return jwt_decode<TokenPayload>(token);
    } catch (error) {
      console.error('Erro ao decodificar token:', error);
      return null;
    }
  }

  isTokenExpired(): boolean {
    const payload = this.getPayload();
    if (!payload?.exp) return true;

    const now = Math.floor(Date.now() / 1000);
    return payload.exp < now;
  }

  getRole(): string | null {
    const payload = this.getPayload();
    return payload?.role ?? null;
  }

  hasRole(role: RoleUsuario): boolean {
    return this.getRole() === role;
  }

  isAuthenticated(): boolean {
    return this.hasToken() && !this.isTokenExpired();
  }

  getLogin(): string | null {
    const payload = this.getPayload();
    return payload?.sub ?? null;
  }

  getUserId(): number | null {
    return this.getPayload()?.userId ?? null;
  }

  getMotoboyId(): number | null {
    return this.getPayload()?.motoboyId ?? null;
  }

  getSolicitanteId(): number | null {
    return this.getPayload()?.solicitanteId ?? null;
  }
}
