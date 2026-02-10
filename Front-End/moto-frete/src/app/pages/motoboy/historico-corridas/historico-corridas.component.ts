import { Component } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';

@Component({
  selector: 'app-historico-corridas',
  imports: [MatCardModule, MatProgressBarModule, MatTableModule],
  templateUrl: './historico-corridas.component.html',
  styleUrl: './historico-corridas.component.scss',
})
export class HistoricoCorridasComponent {}
