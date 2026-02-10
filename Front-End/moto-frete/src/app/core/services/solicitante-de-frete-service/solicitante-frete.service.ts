import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class SolicitanteFreteService {

  // constructor(private http: HttpClient) { }
  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/solicitanteFrete';

  // cadastrar(dados: CadastroSolicitanteFreteRequest): Observable<void> {
  //   return this.http.post<void>(`${this.apiUrl}/cadastro`, dados);
  // }
}
