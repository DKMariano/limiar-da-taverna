import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';
import { MatToolbarModule } from '@angular/material/toolbar';
import { AlunoService } from '../../alunos/services/aluno-service';
import { CATEGORIAS, Curso } from '../../cursos/model/curso';
import { MatriculaService } from '../../matriculas/services/matricula-service';
import { Pagina } from '../../shared/model/pagina';
import { CategoriaPipe } from '../../shared/pipes/categoria-pipe';
import { AvisoService } from '../../shared/services/aviso-service';
import { CatalogoLista } from '../catalogo-lista/catalogo-lista';
import { CatalogoService, FiltroCatalogo } from '../services/catalogo-service';

/**
 * Página do Catálogo (/catalogo): busca, filtro de categoria, paginação e matrícula
 * do aluno atual nos cursos publicados. É uma cópia reduzida da página de Cursos.
 */
@Component({
  imports: [
    ReactiveFormsModule,
    MatCardModule,
    MatToolbarModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatPaginatorModule,
    MatProgressSpinnerModule,
    CategoriaPipe,
    CatalogoLista,
  ],
  selector: 'app-catalogo',
  styleUrl: './catalogo.scss',
  templateUrl: './catalogo.html',
})
export class Catalogo implements OnInit {
  private readonly catalogoService = inject(CatalogoService);
  private readonly matriculaService = inject(MatriculaService);
  private readonly alunoService = inject(AlunoService);
  private readonly avisoService = inject(AvisoService);
  private readonly formBuilder = inject(NonNullableFormBuilder);

  protected readonly categorias = CATEGORIAS;

  /** Aluno atual (signal só de leitura); null até a lista de alunos carregar ou com o back desligado. */
  protected readonly alunoAtual = this.alunoService.alunoAtual;

  /** true enquanto a matrícula é enviada ao back; desativa os botões para evitar clique duplo. */
  protected readonly matriculando = signal(false);

  /** Página mostrada na tela; null enquanto carrega (aparece o spinner). */
  protected readonly pagina = signal<Pagina<Curso> | null>(null);

  protected readonly formFiltro = this.formBuilder.group({
    titulo: [''],
    categoria: [''],
  });

  /** Filtro em uso. Só muda ao clicar em Filtrar (ou Enter), para a paginação não usar um texto pela metade. */
  private filtro: FiltroCatalogo = this.formFiltro.getRawValue();
  private indicePagina = 0;
  private tamanhoPagina = 6;

  /** Carrega a primeira página ao abrir a tela. */
  ngOnInit(): void {
    this.carregar();
  }

  /** Busca no back a página atual de cursos publicados, com o filtro em uso. */
  carregar(): void {
    this.pagina.set(null);
    this.catalogoService.listar(this.filtro, this.indicePagina, this.tamanhoPagina).subscribe({
      next: (pagina) => {
        // A página ficou vazia (ex.: tamanho maior que o total): volta para a página anterior.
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

  /** Esvazia o filtro e mostra todos os cursos publicados. */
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
   * Matricula o aluno atual no curso do card clicado.
   * A RN01 (curso publicado e matrícula única) é verificada no back; aqui só mostramos a mensagem do 409.
   *
   * @param curso curso do card clicado
   */
  matricular(curso: Curso): void {
    const aluno = this.alunoAtual();
    if (!aluno) {
      return;
    }
    this.matriculando.set(true);
    this.matriculaService.matricular(aluno.id, curso.id).subscribe({
      next: (matricula) => {
        this.avisoService.sucesso(
          `Matrícula feita: ${matricula.alunoNome} em "${matricula.cursoTitulo}".`,
        );
        this.matriculando.set(false);
      },
      error: (erro) => {
        this.avisoService.erro(erro);
        this.matriculando.set(false);
      },
    });
  }
}
