import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatListModule } from '@angular/material/list';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { FreteService } from '../../../core/services/frete-service/frete.service';
import { Frete } from '../../../core/models/frete/frete.model';
import { UsuarioService } from '../../../core/services/usuario-service/usuario.service';
import { switchMap } from 'rxjs';

@Component({
  selector: 'app-novo-frete',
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
  templateUrl: './novo-frete.component.html',
  styleUrl: './novo-frete.component.scss',
})
export class NovoFreteComponent {
  private fb = inject(FormBuilder);
  private freteService = inject(FreteService);

  frete?: Frete;
  loading: boolean = false;

  formFrete = this.fb.group({
    origem: ['', Validators.required],
    destino: ['', Validators.required],
    descricao: ['', Validators.required],
  });

  adicionarFrete() {
    if (this.formFrete.valid) {
        this.loading = true;

      this.freteService.inserirFrete(
          this.formFrete.value.origem as string,
          this.formFrete.value.destino as string,
        ).subscribe({
          next: (res) => {
            alert('Frete inserido com sucesso!');
            window.location.reload();
          },
          error: (err) => {
            alert('Erro: ' + err);
            this.loading = false;
          },
        });
    }
  }
}
