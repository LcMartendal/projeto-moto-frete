import { Component } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';
import { MatFormFieldModule } from '@angular/material/form-field';

@Component({
  selector: 'app-metas',
  imports: [MatCardModule, MatProgressBarModule, MatTableModule, MatFormFieldModule],
  templateUrl: './metas.component.html',
  styleUrl: './metas.component.scss',
})
export class MetasComponent {}
