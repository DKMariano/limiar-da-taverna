import { Component, effect, inject, signal } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatToolbarModule } from '@angular/material/toolbar';
import { AlunoService } from '../../alunos/services/aluno-service';
import { AvisoService } from '../../shared/services/aviso-service';
import { MeusCursosLista } from '../meus-cursos-lista/meus-cursos-lista';
import { MeuCurso } from '../model/meu-curso';
import { MeusCursosService } from '../services/meus-cursos-service';

/** Página que exibe os cursos matriculados do aluno atual. */
@Component({
  imports: [MatCardModule, MatToolbarModule, MatProgressSpinnerModule, MeusCursosLista],
  selector: 'app-meus-cursos',
  styleUrl: './meus-cursos.scss',
  templateUrl: './meus-cursos.html',
})
export class MeusCursos {
  private readonly meusCursosService = inject(MeusCursosService);
  private readonly alunoService = inject(AlunoService);
  private readonly avisoService = inject(AvisoService);

  protected readonly alunoAtual = this.alunoService.alunoAtual;
  protected readonly cursos = signal<MeuCurso[] | null>(null);

  /** Atualiza a lista sempre que o aluno selecionado mudar. */
  constructor() {
    effect(() => {
      const aluno = this.alunoAtual();
      if (aluno) {
        this.carregar(aluno.id);
      }
    });
  }

  /**
   * Carrega as matrículas do aluno.
   *
   * @param alunoId id do aluno
   */
  private carregar(alunoId: number): void {
    this.cursos.set(null);
    this.meusCursosService.listar(alunoId).subscribe({
      next: (cursos) => this.cursos.set(cursos),
      error: (erro) => {
        // Garante que o spinner pare caso ocorra erro na requisição.
        this.cursos.set([]);
        this.avisoService.erroAoCarregar(erro);
      },
    });
  }
}
