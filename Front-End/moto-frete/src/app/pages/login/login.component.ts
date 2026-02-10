import { Component, inject } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../core/services/autenticacao-service/auth.service';
// Angular Material
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { RoleUsuario } from '../../core/models/usuario/update.model';

@Component({
  selector: 'app-login',
  standalone: true,
  imports:
    [
      CommonModule,
      FormsModule,
      ReactiveFormsModule,
      MatFormFieldModule,
      MatInputModule,
      MatButtonModule,
      MatSelectModule,
      MatIconModule,
      RouterModule
    ],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss',
})
export class LoginComponent {

  constructor(private authService: AuthService) { }

  private fb = inject(FormBuilder);

  formLogin = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    senha: ['', [Validators.required, Validators.minLength(6)]],
  });

  logar() {
    if (this.formLogin.invalid) return;

    this.authService.login({
      login: this.formLogin.value.email!,
      senha: this.formLogin.value.senha!
    }).subscribe({
      next: (res) => {
        alert('Login concluído com sucesso!');

        if (this.authService.hasRole(RoleUsuario.SOLICITANTE_FRETE)) {
          window.location.href = '/solicitante-frete';
        } else if (this.authService.hasRole(RoleUsuario.MOTOBOY)) {
          window.location.href = '/motoboy';
        }

      },
      error: (err) => {
        console.error('Erro no login', err);
      }
    });
  }

}
