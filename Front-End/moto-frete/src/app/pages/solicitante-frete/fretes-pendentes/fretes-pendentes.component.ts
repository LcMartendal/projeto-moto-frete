import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatListModule } from '@angular/material/list';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { Frete, StatusFrete } from '../../../core/models/frete/frete.model';
import { FreteService } from '../../../core/services/frete-service/frete.service';
import { UsuarioService } from '../../../core/services/usuario-service/usuario.service';
import { switchMap } from 'rxjs';

@Component({
  selector: 'app-fretes-pendentes',
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatCardModule,
    MatListModule,
    MatToolbarModule,
  ],
  templateUrl: './fretes-pendentes.component.html',
  styleUrl: './fretes-pendentes.component.scss',
})
export class FretesPendentesComponent implements OnInit {
  private freteService = inject(FreteService);
  fretesPendentes: Frete[] = [];

  ngOnInit(): void {
    this.freteService.buscarFretesPorStatus(StatusFrete.PENDENTE).subscribe({
      next: (response) => {
        this.fretesPendentes = response.data.content;
      },
      error: (err) => {
        console.error('Erro ao buscar fretes pendentes:', err);
      },
    });
  }

  apagarFrete(frete: any) {
    this.freteService.deletarFrete(frete.id).subscribe({
          next: (res) => {
            alert('Frete deletado com sucesso!');
            window.location.reload();
          },
          error: (err) => {
            alert('Erro: ' + err);
          },
        });
  }

  freteDetalheAberto: number | null = null;

  detalhesFrete(frete: any) {
    this.freteDetalheAberto =
      this.freteDetalheAberto === frete.id ? null : frete.id;
  }
}
