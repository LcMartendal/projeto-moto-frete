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
import { FreteService } from '../../../core/services/frete-service/frete.service';
import { Frete, StatusFrete } from '../../../core/models/frete/frete.model';
import { switchMap } from 'rxjs';
import { UsuarioService } from '../../../core/services/usuario-service/usuario.service';

@Component({
  selector: 'app-fretes-concluidos',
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
  templateUrl: './fretes-concluidos.component.html',
  styleUrl: './fretes-concluidos.component.scss',
})
export class FretesConcluidosComponent implements OnInit {
  private freteService = inject(FreteService);
  fretesConcluidos: Frete[] = [];

  ngOnInit(): void {
    this.freteService.buscarFretesPorStatus(StatusFrete.CONCLUIDO).subscribe({
      next: (response) => {
        this.fretesConcluidos = response.data.content;
      },
      error: (err) => {
        console.error('Erro ao buscar fretes concluídos:', err);
      },
    });
  }

  freteDetalheAberto: number | null = null;

  detalhesFrete(frete: any) {
    this.freteDetalheAberto =
      this.freteDetalheAberto === frete.id ? null : frete.id;
  }
}
