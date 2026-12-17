import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatExpansionModule } from '@angular/material/expansion';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { RouterLink } from '@angular/router';
import { Aula } from '../../aulas/model/aula';
import { AulaService } from '../../aulas/services/aula-service';
import { Modulo } from '../../modulos/model/modulo';
import { QuizService } from '../../quiz/services/quiz-service';
import { AvisoService } from '../../shared/services/aviso-service';

/** Exibe as aulas de um módulo e o atalho para o quiz, quando houver. */
@Component({
  imports: [
    RouterLink,
    MatExpansionModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
  ],
  selector: 'app-modulo-aulas',
  styleUrl: './modulo-aulas.scss',
  templateUrl: './modulo-aulas.html',
})
export class ModuloAulas implements OnInit {
  private readonly aulaService = inject(AulaService);
  private readonly quizService = inject(QuizService);
  private readonly avisoService = inject(AvisoService);

  readonly modulo = input.required<Modulo>();
  readonly matriculaId = input.required<string>();
  readonly concluidas = input.required<number[]>();
  readonly concluir = output<Aula>();

  protected readonly aulas = signal<Aula[] | null>(null);
  protected readonly temQuiz = signal(false);

  /** Carrega as aulas do módulo e verifica se existe quiz cadastrado. */
  ngOnInit(): void {
    const moduloId = this.modulo().id;

    this.aulaService.listarPorModulo(moduloId).subscribe({
      next: (aulas) => this.aulas.set(aulas),
      error: (erro) => {
        this.aulas.set([]);
        this.avisoService.erroAoCarregar(erro);
      },
    });

    this.quizService.listarQuestoes(moduloId).subscribe({
      next: (questoes) => this.temQuiz.set(questoes.length > 0),
      error: () => this.temQuiz.set(false),
    });
  }
}
