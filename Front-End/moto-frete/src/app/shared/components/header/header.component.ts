import { Component, inject, OnInit } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { AuthService } from '../../../core/services/autenticacao-service/auth.service';
import { CommonModule } from '@angular/common';
import { UsuarioService } from '../../../core/services/usuario-service/usuario.service';

@Component({
  selector: 'app-header',
  imports: [RouterLink, MatToolbarModule, MatButtonModule, CommonModule],
  templateUrl: './header.component.html',
  styleUrl: './header.component.scss',
})
export class HeaderComponent implements OnInit {
  private authService = inject(AuthService);
  private usuarioService = inject(UsuarioService);
  private router = inject(Router);
  hasUser!: boolean;

  ngOnInit(): void {
    if (this.authService.isAuthenticated()) {
      this.hasUser = true;
    } else {
      this.hasUser = false;
    }
  }

  logout() {
    this.authService.logout();
    window.location.href = '/home';
  }

  irParaPaginaFrete() {
    this.usuarioService.usuarioLogado().subscribe({
      next: (usuario) => {
        switch (usuario.data.role) {
          case 'SOLICITANTE_FRETE':
            this.router.navigate(['/solicitante-frete']);
            break;
          case 'MOTOBOY':
            this.router.navigate(['/motoboy']);
            break;
        }
      },
    });
  }
}
