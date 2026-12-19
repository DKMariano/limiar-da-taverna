import { DatePipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';
import { RouterLink } from '@angular/router';
import { SituacaoPipe } from '../../shared/pipes/situacao-pipe';
import { MeuCurso } from '../model/meu-curso';

/** Tabela com os cursos matriculados do aluno. */
@Component({
  imports: [
    DatePipe,
    RouterLink,
    MatTableModule,
    MatProgressBarModule,
    MatButtonModule,
    SituacaoPipe,
  ],
  selector: 'app-meus-cursos-lista',
  styleUrl: './meus-cursos-lista.scss',
  templateUrl: './meus-cursos-lista.html',
})
export class MeusCursosLista {
  readonly cursos = input.required<MeuCurso[]>();

  /** Emitido ao clicar em "Cancelar matrícula"; quem confirma e chama a API é a página. */
  readonly cancelar = output<MeuCurso>();

  protected readonly colunas = ['cursoTitulo', 'dataMatricula', 'progresso', 'situacao', 'acoes'];
}
