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

@Component({
  selector: 'app-fretes-aceitos',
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
  templateUrl: './fretes-aceitos.component.html',
  styleUrl: './fretes-aceitos.component.scss',
})
export class FretesAceitosComponent implements OnInit {
  private freteService = inject(FreteService);
  fretesAceitos: Frete[] = [];

  ngOnInit(): void {
    this.freteService.buscarFretesPorStatus(StatusFrete.ACEITO).subscribe({
      next: (response) => {
        this.fretesAceitos = response.data.content;
      },
      error: (err) => {
        console.error('Erro ao buscar fretes aceitos:', err);
      },
    });
  }

  freteDetalheAberto: number | null = null;

  detalhesFrete(frete: any) {
    this.freteDetalheAberto =
      this.freteDetalheAberto === frete.id ? null : frete.id;
  }
}
