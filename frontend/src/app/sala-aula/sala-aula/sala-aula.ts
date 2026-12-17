import { Component, effect, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatToolbarModule } from '@angular/material/toolbar';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AlunoService } from '../../alunos/services/aluno-service';
import { Aula } from '../../aulas/model/aula';
import { MeusCursosService } from '../../meus-cursos/services/meus-cursos-service';
import { Modulo } from '../../modulos/model/modulo';
import { ModuloService } from '../../modulos/services/modulo-service';
import { AvisoService } from '../../shared/services/aviso-service';
import { ModuloAulas } from '../modulo-aulas/modulo-aulas';
import { ProgressoService } from '../services/progresso-service';

/** Página da sala de aula de uma matrícula, com módulos, aulas e progresso. */
@Component({
  imports: [
    RouterLink,
    MatCardModule,
    MatToolbarModule,
    MatProgressBarModule,
    MatProgressSpinnerModule,
    MatButtonModule,
    ModuloAulas,
  ],
  selector: 'app-sala-aula',
  styleUrl: './sala-aula.scss',
  templateUrl: './sala-aula.html',
})
export class SalaAula {
  private readonly meusCursosService = inject(MeusCursosService);
  private readonly moduloService = inject(ModuloService);
  private readonly progressoService = inject(ProgressoService);
  private readonly alunoService = inject(AlunoService);
  private readonly avisoService = inject(AvisoService);
  private readonly route = inject(ActivatedRoute);

  protected readonly matriculaId = this.route.snapshot.paramMap.get('id') ?? '';
  protected readonly alunoAtual = this.alunoService.alunoAtual;

  protected readonly carregando = signal(false);
  protected readonly matriculaInvalida = signal(false);
  protected readonly cursoTitulo = signal('');
  protected readonly progresso = signal(0);
  protected readonly modulos = signal<Modulo[] | null>(null);
  protected readonly concluidas = signal<number[]>([]);

  /** Recarrega a sala sempre que o aluno selecionado mudar. */
  constructor() {
    effect(() => {
      const aluno = this.alunoAtual();
      if (aluno) {
        this.carregar(aluno.id);
      }
    });
  }

  /**
   * Valida a matrícula do aluno e busca os módulos e aulas já concluídas.
   *
   * @param alunoId id do aluno atual
   */
  private carregar(alunoId: number): void {
    this.carregando.set(true);
    this.matriculaInvalida.set(false);
    this.cursoTitulo.set('');
    this.progresso.set(0);
    this.modulos.set(null);
    this.concluidas.set([]);

    this.meusCursosService.buscarMatricula(alunoId, this.matriculaId).subscribe({
      next: (matricula) => {
        if (!matricula) {
          this.matriculaInvalida.set(true);
          this.carregando.set(false);
          return;
        }
        this.cursoTitulo.set(matricula.cursoTitulo);
        this.progresso.set(matricula.progresso);
        this.carregarConteudo(matricula.cursoId);
      },
      error: (erro) => {
        this.modulos.set([]);
        this.carregando.set(false);
        this.avisoService.erroAoCarregar(erro);
      },
    });
  }

  /**
   * Busca as aulas concluídas da matrícula e os módulos do curso.
   *
   * @param cursoId id do curso da matrícula
   */
  private carregarConteudo(cursoId: number): void {
    this.progressoService.listarConcluidas(this.matriculaId).subscribe({
      next: (ids) => this.concluidas.set(ids),
      error: (erro) => this.avisoService.erro(erro),
    });

    this.moduloService.listarPorCurso(cursoId).subscribe({
      next: (modulos) => {
        this.modulos.set(modulos);
        this.carregando.set(false);
      },
      error: (erro) => {
        this.modulos.set([]);
        this.carregando.set(false);
        this.avisoService.erroAoCarregar(erro);
      },
    });
  }

  /**
   * Marca uma aula como concluída e atualiza a barra de progresso na tela.
   *
   * @param aula aula marcada pelo aluno
   */
  concluir(aula: Aula): void {
    this.progressoService.marcarConcluida(this.matriculaId, aula.id).subscribe({
      next: (resposta) => {
        this.progresso.set(resposta.progresso);
        this.concluidas.set([...this.concluidas(), aula.id]);
        this.avisoService.sucesso('Aula concluída.');
      },
      error: (erro) => this.avisoService.erro(erro),
    });
  }
}
