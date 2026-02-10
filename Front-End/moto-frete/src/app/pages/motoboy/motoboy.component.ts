import { Component } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { RouterModule } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { PontoRota, TipoPonto } from '../../core/models/frete/frete.model';
import { FreteService } from '../../core/services/frete-service/frete.service';

@Component({
  selector: 'app-motoboy',
  standalone: true,
  imports: [
    MatSidenavModule,
    MatListModule,
    MatIconModule,
    MatButtonModule,
    MatProgressBarModule,
    MatToolbarModule,
    RouterModule
  ],
  templateUrl: './motoboy.component.html',
  styleUrl: './motoboy.component.scss',
})
export class MotoboyComponent {}
