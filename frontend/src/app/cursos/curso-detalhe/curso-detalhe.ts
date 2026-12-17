import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatToolbarModule } from '@angular/material/toolbar';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Modulo } from '../../modulos/model/modulo';
import { ModuloDetalhe } from '../../modulos/modulo-detalhe/modulo-detalhe';
import { ModuloService } from '../../modulos/services/modulo-service';
import { CategoriaPipe } from '../../shared/pipes/categoria-pipe';
import { StatusPipe } from '../../shared/pipes/status-pipe';
import { AvisoService } from '../../shared/services/aviso-service';
import { Curso } from '../model/curso';
import { CursoService } from '../services/curso-service';

/**
 * Página de detalhe do curso (/cursos/:id): dados do curso e seus módulos, cada um com as aulas.
 * As aulas são buscadas por cada ModuloDetalhe; aqui ficam o curso, os módulos e a exclusão de módulo.
 */
@Component({
  imports: [
    RouterLink,
    MatCardModule,
    MatToolbarModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    CategoriaPipe,
    StatusPipe,
    ModuloDetalhe,
  ],
  selector: 'app-curso-detalhe',
  styleUrl: './curso-detalhe.scss',
  templateUrl: './curso-detalhe.html',
})
export class CursoDetalhe implements OnInit {
  private readonly cursoService = inject(CursoService);
  private readonly moduloService = inject(ModuloService);
  private readonly avisoService = inject(AvisoService);
  private readonly router = inject(Router);

  /** Id que veio na URL (texto). */
  protected readonly id = inject(ActivatedRoute).snapshot.paramMap.get('id')!;

  /** Curso mostrado no topo; null enquanto carrega (aparece o spinner). */
  protected readonly curso = signal<Curso | null>(null);

  /** Módulos do curso; null enquanto carrega (aparece o spinner). */
  protected readonly modulos = signal<Modulo[] | null>(null);

  /** Começa a carregar a tela. Como o id vem da URL, funciona também com F5. */
  ngOnInit(): void {
    this.carregarCurso();
  }

  /**
   * Busca o curso e, só depois que ele chega, os módulos. Assim, se o curso não existe (404)
   * ou o back está desligado, aparece um aviso só e a tela volta para /cursos,
   * sem um segundo diálogo de erro dos módulos.
   */
  private carregarCurso(): void {
    this.cursoService.buscarPorId(this.id).subscribe({
      next: (curso) => {
        this.curso.set(curso);
        this.carregarModulos();
      },
      error: (erro) => {
        this.avisoService.erro(erro);
        this.router.navigate(['/cursos']);
      },
    });
  }

  /** Busca no back os módulos do curso. Chamado também depois de excluir um módulo. */
  carregarModulos(): void {
    this.modulos.set(null);
    this.moduloService.listarPorCurso(Number(this.id)).subscribe({
      next: (modulos) => this.modulos.set(modulos),
      error: (erro) => {
        // Lista vazia no lugar do spinner, para a tela não ficar carregando para sempre.
        this.modulos.set([]);
        this.avisoService.erroAoCarregar(erro);
      },
    });
  }

  /**
   * Exclui o módulo e as aulas dele, depois da confirmação.
   * Aula concluída e quiz respondido são verificados no back; aqui só mostramos a mensagem do 409.
   *
   * @param modulo módulo do card em que o botão foi clicado
   */
  excluirModulo(modulo: Modulo): void {
    this.avisoService
      .confirmar(`Deseja realmente excluir o módulo "${modulo.titulo}" e todas as aulas dele?`)
      .subscribe((confirmou) => {
        if (!confirmou) {
          return;
        }
        this.moduloService.excluir(modulo.id).subscribe({
          next: () => {
            this.avisoService.sucesso('Módulo excluído.');
            this.carregarModulos();
          },
          error: (erro) => this.avisoService.erro(erro),
        });
      });
  }
}
