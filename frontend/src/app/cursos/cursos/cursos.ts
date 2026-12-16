import { Component } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatToolbarModule } from '@angular/material/toolbar';

/** Página de Cursos (/cursos). */
@Component({
  imports: [MatCardModule, MatToolbarModule],
  selector: 'app-cursos',
  styleUrl: './cursos.scss',
  templateUrl: './cursos.html',
})
export class Cursos {}

