import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, switchMap } from 'rxjs';
import { ApiResponse, Page } from '../../models/api-response.model';
import {
  DadosRequestFrete,
  DadosResponseFrete,
  Frete,
  PontoRota,
  StatusFrete,
} from '../../models/frete/frete.model';
import { AuthService } from '../autenticacao-service/auth.service';

@Injectable({
  providedIn: 'root',
})
export class FreteService {
  private apiUrl = 'http://localhost:8080/fretes';
  private pontosSubject = new BehaviorSubject<PontoRota[]>([]);
  pontos$ = this.pontosSubject.asObservable();
  constructor(
    private http: HttpClient,
    private authService: AuthService,
  ) { }

  inserirFrete(
    origem: string,
    destino: string,
  ): Observable<ApiResponse<DadosResponseFrete>> {
    const dados: DadosRequestFrete = {
      criadorId: this.authService.getSolicitanteId() as number,
      origem: origem,
      destino: destino,
    };

    return this.http.post<ApiResponse<DadosResponseFrete>>(
      `${this.apiUrl}/inserir`,
      dados
    );
  }

  deletarFrete(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/${id}`);
  }

  concluirFrete(id: number): Observable<void> {
    return this.http.put<void>(
      `${this.apiUrl}/concluir/${id}`,
      null);
  }

  buscarFretesPorStatus(
    statusFrete: StatusFrete,
  ): Observable<ApiResponse<Page<Frete>>> {
    const id = this.authService.getUserId() as number;

    return this.http.get<ApiResponse<Page<Frete>>>(
      `${this.apiUrl}/${statusFrete}/${id}`,
    );
  }

  buscarFretesDisponiveis(): Observable<ApiResponse<Page<Frete>>> {
    const id = this.authService.getMotoboyId() as number;

    return this.http.get<ApiResponse<Page<Frete>>>(
      `${this.apiUrl}/pendentes/${id}`,
    );
  }

  aceitarFrete(freteId: number): Observable<void> {
    const id = this.authService.getMotoboyId() as number;

    return this.http.put<void>(`${this.apiUrl}/${freteId}/aceitar/${id}`, null);
  }

  rota(): Observable<ApiResponse<PontoRota[]>> {
    const id = this.authService.getMotoboyId() as number;

    return this.http.get<ApiResponse<PontoRota[]>>(`${this.apiUrl}/rota/${id}`);
  }

  inserirPontos(pontos: PontoRota[]) {
    this.pontosSubject.next(pontos);
  }

  pontos(): PontoRota[] {
    return this.pontosSubject.getValue();
  }
}
