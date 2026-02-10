import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import {
  ApiResponse,
  InformacoesUsuarioLogado,
} from '../../models/api-response.model';
import { DadosRequestAtualizarUsuario, Usuario } from '../../models/usuario/usuario.model';
import { AuthService } from '../autenticacao-service/auth.service';

@Injectable({
  providedIn: 'root',
})
export class UsuarioService {
  private apiUrl = 'http://localhost:8080/usuarios';

  constructor(private http: HttpClient, private authService: AuthService) { }

  atualizarUsuario(dados: DadosRequestAtualizarUsuario): Observable<void> {
    const id = this.authService.getUserId() as number;
    console.log(id)

    return this.http.put<void>(`${this.apiUrl}/${id}`, dados);
  }

  deletarUsuario(): Observable<void> {
    const id = this.authService.getUserId() as number;
    this.authService.logout();

    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  usuarioLogado(): Observable<ApiResponse<InformacoesUsuarioLogado>> {
    return this.http.get<ApiResponse<InformacoesUsuarioLogado>>(
      `${this.apiUrl}/me`
    );
  }
}
