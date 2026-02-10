import { BehaviorSubject, Observable, tap } from 'rxjs';
import { ApiResponseToken } from '../../models/api-response.model';
import { AuthUser, DadosRequestCadastroUsuario, LoginRequest } from '../../models/usuario/auth.model';
import { RoleUsuario } from '../../models/usuario/update.model';
import { TokenService } from './token.service';
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private apiUrl = 'http://localhost:8080/auth';

  private authUserSubject = new BehaviorSubject<AuthUser | null>(null);
  authUser$ = this.authUserSubject.asObservable();

  constructor(
    private http: HttpClient,
    private tokenService: TokenService,
  ) {
    this.restoreSession();
  }

  register(dados: DadosRequestCadastroUsuario): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/registro`, dados)
  }

  login(dados: LoginRequest): Observable<ApiResponseToken<string>> {
    return this.http
      .post<ApiResponseToken<string>>(`${this.apiUrl}/login`, dados)
      .pipe(
        tap(({ token }) => {
          this.tokenService.setToken(token);
          this.buildAuthUserFromToken();
        }),
      );
  }

  logout(): void {
    this.tokenService.removeToken();
    this.authUserSubject.next(null);
  }

  isAuthenticated(): boolean {
    return this.tokenService.isAuthenticated();
  }

  hasRole(role: RoleUsuario): boolean {
    return this.authUserSubject.value?.role === role;
  }

  getUserId(): number | null {
    return this.authUserSubject.value?.userId ?? null;
  }

  getMotoboyId(): number | null {
    return this.authUserSubject.value?.motoboyId ?? null;
  }

  getSolicitanteId(): number | null {
    return this.authUserSubject.value?.solicitanteId ?? null;
  }

  private restoreSession(): void {
    if (this.tokenService.isAuthenticated()) {
      this.buildAuthUserFromToken();
    }
  }

  private buildAuthUserFromToken(): void {
    const payload = this.tokenService.getPayload();
    if (!payload) return;

    this.authUserSubject.next({
      userId: payload.userId,
      role: payload.role as RoleUsuario,
      motoboyId: payload.motoboyId,
      solicitanteId: payload.solicitanteId,
    });
  }
}
