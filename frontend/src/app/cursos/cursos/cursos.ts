import { Component, effect, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';
import { MatToolbarModule } from '@angular/material/toolbar';
import { Router, RouterLink } from '@angular/router';
import { InstrutorService } from '../../instrutores/services/instrutor-service';
import { PerfilService } from '../../shared/services/perfil-service';
import { Pagina } from '../../shared/model/pagina';
import { CategoriaPipe } from '../../shared/pipes/categoria-pipe';
import { StatusPipe } from '../../shared/pipes/status-pipe';
import { AvisoService } from '../../shared/services/aviso-service';
import { CursosLista } from '../cursos-lista/cursos-lista';
import { CATEGORIAS, Curso, FiltroCursos, STATUS } from '../model/curso';
import { CursoService } from '../services/curso-service';

/**
 * Página de Cursos (/cursos): filtros, tabela, paginação e as ações de cada curso.
 * É o molde das outras telas de lista.
 */
@Component({
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatToolbarModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatPaginatorModule,
    MatProgressSpinnerModule,
    CategoriaPipe,
    StatusPipe,
    CursosLista,
  ],
  selector: 'app-cursos',
  styleUrl: './cursos.scss',
  templateUrl: './cursos.html',
})
export class Cursos {
  private readonly cursoService = inject(CursoService);
  private readonly perfilService = inject(PerfilService);
  private readonly instrutorService = inject(InstrutorService);
  private readonly avisoService = inject(AvisoService);
  private readonly router = inject(Router);
  private readonly formBuilder = inject(NonNullableFormBuilder);

  protected readonly categorias = CATEGORIAS;
  protected readonly listaStatus = STATUS;

  /** Página mostrada na tela; null enquanto carrega (aparece o spinner). */
  protected readonly pagina = signal<Pagina<Curso> | null>(null);

  protected readonly formFiltro = this.formBuilder.group({
    titulo: [''],
    categoria: [''],
    status: [''],
  });

  /** Filtro em uso. Só muda ao clicar em Filtrar, para a paginação não usar um texto pela metade. */
  private filtro: FiltroCursos = this.formFiltro.getRawValue();
  private indicePagina = 0;
  private tamanhoPagina = 5;
  private instrutorId: number | undefined;

  /**
   * Aguarda o perfil e o instrutor selecionado. Na Área do Instrutor, a listagem
   * recebe o ID do instrutor; o restante da tela continua sendo o componente existente.
   */
  constructor() {
    effect(() => {
      if (this.perfilService.perfilAtual() !== 'INSTRUTOR') {
        this.router.navigateByUrl('/inicio');
        return;
      }

      const instrutor = this.instrutorService.instrutorAtual();
      if (instrutor && this.instrutorId !== instrutor.id) {
        this.instrutorId = instrutor.id;
        this.indicePagina = 0;
        this.carregar();
      }
    });
  }

  /** Busca no back a página atual, com o filtro em uso. Chamado também depois de cada ação. */
  carregar(): void {
    this.pagina.set(null);
    this.cursoService
      .listar(this.filtro, this.indicePagina, this.tamanhoPagina, this.instrutorId)
      .subscribe({
        next: (pagina) => {
          // Excluiu o único curso da última página: volta para a página anterior.
          if (pagina.conteudo.length === 0 && this.indicePagina > 0) {
            this.indicePagina--;
            this.carregar();
            return;
          }
          this.pagina.set(pagina);
        },
        error: (erro) => {
          // Página vazia no lugar do spinner, para a tela não ficar carregando para sempre.
          this.pagina.set({
            conteudo: [],
            pagina: 0,
            tamanho: this.tamanhoPagina,
            totalElementos: 0,
            totalPaginas: 0,
          });
          this.avisoService.erroAoCarregar(erro);
        },
      });
  }

  /** Aplica o que foi preenchido no filtro e volta para a primeira página. */
  filtrar(): void {
    this.filtro = this.formFiltro.getRawValue();
    this.indicePagina = 0;
    this.carregar();
  }

  /** Esvazia o filtro e mostra todos os cursos. */
  limparFiltro(): void {
    this.formFiltro.reset();
    this.filtrar();
  }

  /**
   * Troca de página ou de quantidade por página.
   *
   * @param evento página e tamanho escolhidos no paginador
   */
  mudarPagina(evento: PageEvent): void {
    this.indicePagina = evento.pageIndex;
    this.tamanhoPagina = evento.pageSize;
    this.carregar();
  }

  /**
   * Abre a tela de módulos e aulas do curso.
   *
   * @param curso curso da linha clicada
   */
  detalhar(curso: Curso): void {
    this.router.navigate(['/cursos', curso.id]);
  }

  /**
   * Abre o formulário de edição.
   *
   * @param curso curso da linha clicada
   */
  editar(curso: Curso): void {
    this.router.navigate(['/cursos/edit', curso.id]);
  }

  /**
   * Publica ou arquiva o curso.
   *
   * @param curso curso da linha clicada
   * @param status novo status
   */
  alterarStatus(curso: Curso, status: string): void {
    this.cursoService.alterarStatus(curso.id, status).subscribe({
      next: () => {
        this.avisoService.sucesso('Status do curso alterado.');
        this.carregar();
      },
      error: (erro) => this.avisoService.erro(erro),
    });
  }

  /**
   * Exclui o curso, depois da confirmação.
   * A RN04 (curso com matrícula) é verificada no back; aqui só mostramos a mensagem do 409.
   *
   * @param curso curso da linha clicada
   */
  excluir(curso: Curso): void {
    this.avisoService
      .confirmar(`Deseja realmente excluir o curso "${curso.titulo}"?`)
      .subscribe((confirmou) => {
        if (!confirmou) {
          return;
        }
        this.cursoService.excluir(curso.id).subscribe({
          next: () => {
            this.avisoService.sucesso('Curso excluído.');
            this.carregar();
          },
          error: (erro) => this.avisoService.erro(erro),
        });
      });
  }
}
