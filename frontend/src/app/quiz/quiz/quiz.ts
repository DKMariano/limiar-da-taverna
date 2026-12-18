import { Component, effect, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatRadioModule } from '@angular/material/radio';
import { MatToolbarModule } from '@angular/material/toolbar';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AlunoService } from '../../alunos/services/aluno-service';
import { MeusCursosService } from '../../meus-cursos/services/meus-cursos-service';
import { AvisoService } from '../../shared/services/aviso-service';
import { Questao, ResultadoQuiz } from '../model/questao';
import { QuizService } from '../services/quiz-service';

/** Página do quiz de um módulo. */
@Component({
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatToolbarModule,
    MatRadioModule,
    MatButtonModule,
    MatProgressSpinnerModule,
  ],
  selector: 'app-quiz',
  styleUrl: './quiz.scss',
  templateUrl: './quiz.html',
})
export class Quiz {
  private readonly quizService = inject(QuizService);
  private readonly meusCursosService = inject(MeusCursosService);
  private readonly alunoService = inject(AlunoService);
  private readonly avisoService = inject(AvisoService);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  private readonly route = inject(ActivatedRoute);

  protected readonly matriculaId = this.route.snapshot.paramMap.get('id') ?? '';
  protected readonly moduloId = Number(this.route.snapshot.paramMap.get('moduloId'));

  protected readonly alunoAtual = this.alunoService.alunoAtual;
  protected readonly carregando = signal(false);
  protected readonly matriculaInvalida = signal(false);
  protected readonly cursoTitulo = signal('');
  protected readonly questoes = signal<Questao[] | null>(null);
  protected readonly resultado = signal<ResultadoQuiz | null>(null);
  protected readonly enviando = signal(false);

  protected readonly form = this.formBuilder.record<string>({});

  /** Recarrega o quiz quando o aluno selecionado muda. */
  constructor() {
    effect(() => {
      const aluno = this.alunoAtual();
      if (aluno) {
        this.carregar(aluno.id);
      }
    });
  }

  /**
   * Valida se a matrícula pertence ao aluno atual antes de carregar as questões.
   *
   * @param alunoId id do aluno atual
   */
  private carregar(alunoId: number): void {
    this.carregando.set(true);
    this.matriculaInvalida.set(false);
    this.cursoTitulo.set('');
    this.questoes.set(null);
    this.resultado.set(null);

    for (const chave of Object.keys(this.form.controls)) {
      this.form.removeControl(chave);
    }

    this.meusCursosService.buscarMatricula(alunoId, this.matriculaId).subscribe({
      next: (matricula) => {
        if (!matricula) {
          this.matriculaInvalida.set(true);
          this.carregando.set(false);
          return;
        }
        this.cursoTitulo.set(matricula.cursoTitulo);
        this.carregarQuestoes();
      },
      error: (erro) => {
        this.questoes.set([]);
        this.carregando.set(false);
        this.avisoService.erroAoCarregar(erro);
      },
    });
  }

  /** Busca as questões do módulo e cria um campo obrigatório para cada uma. */
  private carregarQuestoes(): void {
    this.quizService.listarQuestoes(this.moduloId).subscribe({
      next: (questoes) => {
        for (const questao of questoes) {
          this.form.setControl(
            String(questao.id),
            this.formBuilder.control('', Validators.required),
          );
        }
        this.questoes.set(questoes);
        this.carregando.set(false);
      },
      error: (erro) => {
        this.questoes.set([]);
        this.carregando.set(false);
        this.avisoService.erroAoCarregar(erro);
      },
    });
  }

  /** Envia as respostas para correção no back-end. */
  enviar(): void {
    this.enviando.set(true);
    const valores = this.form.getRawValue();
    const respostas = this.questoes()!.map((questao) => ({
      questaoId: questao.id,
      alternativa: valores[questao.id],
    }));

    this.quizService.corrigir(this.matriculaId, this.moduloId, respostas).subscribe({
      next: (resultado) => {
        this.resultado.set(resultado);
        this.enviando.set(false);
      },
      error: (erro) => {
        this.avisoService.erro(erro);
        this.enviando.set(false);
      },
    });
  }

  /** Limpa as respostas e o resultado para permitir uma nova tentativa. */
  refazer(): void {
    this.form.reset();
    this.resultado.set(null);
  }
}
