# Etapa 2.4: código arquivo por arquivo

Os mesmos arquivos estão no `front-etapa-2.4.zip`. Caminhos a partir da raiz do repositório.

## `frontend/src/app/app.config.ts`

```ts
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { MatPaginatorIntl } from '@angular/material/paginator';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { paginadorPortugues } from './shared/paginador-portugues';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    { provide: MatPaginatorIntl, useFactory: paginadorPortugues },
  ],
};
```

## `frontend/src/app/cursos/cursos-lista/cursos-lista.html`

```html
<div class="rolagem">
  <table mat-table [dataSource]="cursos()">
    <ng-container matColumnDef="titulo">
      <th mat-header-cell *matHeaderCellDef>Título</th>
      <td mat-cell *matCellDef="let curso">{{ curso.titulo }}</td>
    </ng-container>

    <ng-container matColumnDef="categoria">
      <th mat-header-cell *matHeaderCellDef>Categoria</th>
      <td mat-cell *matCellDef="let curso">{{ curso.categoria | categoria }}</td>
    </ng-container>

    <ng-container matColumnDef="instrutor">
      <th mat-header-cell *matHeaderCellDef>Instrutor</th>
      <td mat-cell *matCellDef="let curso">{{ curso.instrutorNome }}</td>
    </ng-container>

    <ng-container matColumnDef="cargaHoraria">
      <th mat-header-cell *matHeaderCellDef>Carga horária</th>
      <td mat-cell *matCellDef="let curso">{{ curso.cargaHoraria }} h</td>
    </ng-container>

    <ng-container matColumnDef="status">
      <th mat-header-cell *matHeaderCellDef>Status</th>
      <td mat-cell *matCellDef="let curso">{{ curso.status | status }}</td>
    </ng-container>

    <ng-container matColumnDef="acoes">
      <th mat-header-cell *matHeaderCellDef>Ações</th>
      <td mat-cell *matCellDef="let curso" class="acoes">
        @if (curso.status === 'PUBLICADO') {
          <button
            mat-mini-fab
            class="btn-accent"
            title="Arquivar"
            [attr.aria-label]="'Arquivar ' + curso.titulo"
            (click)="arquivar.emit(curso)"
          >
            <mat-icon>archive</mat-icon>
          </button>
        } @else {
          <button
            mat-mini-fab
            class="btn-accent"
            title="Publicar"
            [attr.aria-label]="'Publicar ' + curso.titulo"
            (click)="publicar.emit(curso)"
          >
            <mat-icon>publish</mat-icon>
          </button>
        }
        <button
          mat-mini-fab
          class="btn-warn"
          title="Excluir"
          [attr.aria-label]="'Excluir ' + curso.titulo"
          (click)="excluir.emit(curso)"
        >
          <mat-icon>delete</mat-icon>
        </button>
      </td>
    </ng-container>

    <tr mat-header-row *matHeaderRowDef="colunas"></tr>
    <tr mat-row *matRowDef="let linha; columns: colunas"></tr>
  </table>
</div>
```

## `frontend/src/app/cursos/cursos-lista/cursos-lista.scss`

```scss
// No celular a tabela rola dentro desta caixa, e não a página inteira (barema B2).
.rolagem {
  overflow-x: auto;
}

table {
  width: 100%;
  min-width: 700px;
}

// Mantém os botões lado a lado.
.acoes {
  white-space: nowrap;

  button {
    margin-right: 8px;
  }
}
```

## `frontend/src/app/cursos/cursos-lista/cursos-lista.ts`

```ts
import { Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { CategoriaPipe } from '../../shared/pipes/categoria-pipe';
import { StatusPipe } from '../../shared/pipes/status-pipe';
import { Curso } from '../model/curso';

/**
 * Tabela de cursos. Só mostra os dados e avisa a página quando um botão é clicado;
 * quem chama o service é a página Cursos.
 */
@Component({
  imports: [MatTableModule, MatButtonModule, MatIconModule, CategoriaPipe, StatusPipe],
  selector: 'app-cursos-lista',
  styleUrl: './cursos-lista.scss',
  templateUrl: './cursos-lista.html',
})
export class CursosLista {
  /** Cursos recebidos da página. */
  readonly cursos = input.required<Curso[]>();

  /** Avisos para a página: cada um leva o curso da linha clicada. */
  readonly publicar = output<Curso>();
  readonly arquivar = output<Curso>();
  readonly excluir = output<Curso>();

  /** Colunas, na ordem em que aparecem. Coluna nova: crie o matColumnDef no HTML e inclua o nome aqui. */
  protected readonly colunas = [
    'titulo',
    'categoria',
    'instrutor',
    'cargaHoraria',
    'status',
    'acoes',
  ];
}
```

## `frontend/src/app/cursos/cursos/cursos.html`

```html
<mat-card>
  <mat-toolbar><h1>Cursos</h1></mat-toolbar>

  <mat-card-content>
    <form [formGroup]="formFiltro" (ngSubmit)="filtrar()" class="filtros">
      <mat-form-field>
        <mat-label>Título</mat-label>
        <input matInput formControlName="titulo" />
      </mat-form-field>

      <mat-form-field>
        <mat-label>Categoria</mat-label>
        <mat-select formControlName="categoria">
          <mat-option value="">Todas</mat-option>
          @for (categoria of categorias; track categoria) {
            <mat-option [value]="categoria">{{ categoria | categoria }}</mat-option>
          }
        </mat-select>
      </mat-form-field>

      <mat-form-field>
        <mat-label>Status</mat-label>
        <mat-select formControlName="status">
          <mat-option value="">Todos</mat-option>
          @for (status of listaStatus; track status) {
            <mat-option [value]="status">{{ status | status }}</mat-option>
          }
        </mat-select>
      </mat-form-field>

      <button mat-raised-button class="btn-primary" type="submit">Filtrar</button>
      <button mat-button type="button" (click)="limparFiltro()">Limpar</button>
    </form>

    @if (pagina(); as pagina) {
      @if (pagina.conteudo.length > 0) {
        <app-cursos-lista
          [cursos]="pagina.conteudo"
          (publicar)="alterarStatus($event, 'PUBLICADO')"
          (arquivar)="alterarStatus($event, 'ARQUIVADO')"
          (excluir)="excluir($event)"
        ></app-cursos-lista>
      } @else {
        <p class="lista-vazia">Nenhum curso encontrado.</p>
      }

      <mat-paginator
        [length]="pagina.totalElementos"
        [pageIndex]="pagina.pagina"
        [pageSize]="pagina.tamanho"
        [pageSizeOptions]="[5, 10, 15]"
        showFirstLastButtons
        (page)="mudarPagina($event)"
        aria-label="Escolher a página de cursos"
      ></mat-paginator>
    } @else {
      <div class="carregando">
        <mat-spinner aria-label="Carregando cursos"></mat-spinner>
      </div>
    }
  </mat-card-content>
</mat-card>
```

## `frontend/src/app/cursos/cursos/cursos.scss`

```scss
// Os campos ficam lado a lado e descem para a linha de baixo quando não cabem.
.filtros {
  display: flex;
  flex-wrap: wrap;
  gap: 0 16px;
  padding: 16px 0;

  mat-form-field {
    flex: 1 1 200px;
  }

  // Centraliza os botões na altura dos campos.
  button {
    margin-top: 8px;
  }
}
```

## `frontend/src/app/cursos/cursos/cursos.ts`

```ts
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
export class Cursos implements OnInit {
  private readonly cursoService = inject(CursoService);
  private readonly avisoService = inject(AvisoService);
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

  /** Carrega a primeira página ao abrir a tela. */
  ngOnInit(): void {
    this.carregar();
  }

  /** Busca no back a página atual, com o filtro em uso. Chamado também depois de cada ação. */
  carregar(): void {
    this.pagina.set(null);
    this.cursoService.listar(this.filtro, this.indicePagina, this.tamanhoPagina).subscribe({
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
```

## `frontend/src/app/cursos/model/curso.ts`

```ts
/** Curso devolvido pela API (CursoSaidaDTO do back). */
export interface Curso {
  id: number;
  titulo: string;
  descricao: string;
  cargaHoraria: number;
  categoria: string;
  status: string;
  instrutorId: number;
  instrutorNome: string;
}

/** Filtros da lista de cursos. Texto vazio quer dizer "sem filtro". */
export interface FiltroCursos {
  titulo: string;
  categoria: string;
  status: string;
}

/** Valores do enum CategoriaCurso do back. Para mostrar na tela, use o pipe categoria. */
export const CATEGORIAS = ['FUNDAMENTOS', 'MESTRAGEM', 'PERSONAGENS', 'CENARIOS', 'SISTEMAS'];

/** Valores do enum StatusCurso do back. Para mostrar na tela, use o pipe status. */
export const STATUS = ['RASCUNHO', 'PUBLICADO', 'ARQUIVADO'];
```

## `frontend/src/app/cursos/services/curso-service.ts`

```ts
import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Pagina } from '../../shared/model/pagina';
import { Curso, FiltroCursos } from '../model/curso';

/** Chamadas HTTP de /api/cursos. Os componentes nunca usam o HttpClient direto (RNF15). */
@Service()
export class CursoService {
  private readonly API = '/api/cursos';
  private readonly httpClient = inject(HttpClient);

  /**
   * Busca uma página de cursos. O filtro é feito no banco, pelo back.
   *
   * @param filtro título, categoria e status (texto vazio = sem filtro)
   * @param pagina número da página, começando em 0
   * @param tamanho quantidade de cursos por página
   * @returns página de cursos em ordem de título
   */
  listar(filtro: FiltroCursos, pagina: number, tamanho: number): Observable<Pagina<Curso>> {
    return this.httpClient.get<Pagina<Curso>>(this.API, {
      params: { ...filtro, pagina, tamanho },
    });
  }

  /**
   * Muda o status do curso. É um endereço separado porque o PUT do curso não aceita status (RNF27).
   *
   * @param id id do curso
   * @param status RASCUNHO, PUBLICADO ou ARQUIVADO
   * @returns curso atualizado
   */
  alterarStatus(id: number, status: string): Observable<Curso> {
    return this.httpClient.put<Curso>(`${this.API}/${id}/status`, { status });
  }

  /**
   * Exclui o curso. Se houver matrícula, o back responde 409 (RN04).
   *
   * @param id id do curso
   * @returns conclui sem conteúdo (204)
   */
  excluir(id: number): Observable<void> {
    return this.httpClient.delete<void>(`${this.API}/${id}`);
  }
}
```

## `frontend/src/app/shared/model/pagina.ts`

```ts
/**
 * Uma página de resultados (PaginaDTO do back).
 * O <T> é o tipo dos itens: Pagina<Curso> é uma página de cursos.
 */
export interface Pagina<T> {
  conteudo: T[];
  pagina: number;
  tamanho: number;
  totalElementos: number;
  totalPaginas: number;
}
```

## `frontend/src/app/shared/paginador-portugues.ts`

```ts
import { MatPaginatorIntl } from '@angular/material/paginator';

/**
 * Textos do mat-paginator em português (o padrão do Material é em inglês).
 * Registrado no app.config.ts, vale para todas as telas.
 *
 * @returns textos usados pelo paginador
 */
export function paginadorPortugues(): MatPaginatorIntl {
  const textos = new MatPaginatorIntl();
  textos.itemsPerPageLabel = 'Itens por página:';
  textos.firstPageLabel = 'Primeira página';
  textos.previousPageLabel = 'Página anterior';
  textos.nextPageLabel = 'Próxima página';
  textos.lastPageLabel = 'Última página';
  textos.getRangeLabel = (pagina, tamanho, total) => {
    if (total === 0) {
      return '0 de 0';
    }
    const primeiro = pagina * tamanho + 1;
    const ultimo = Math.min(primeiro + tamanho - 1, total);
    return `${primeiro} a ${ultimo} de ${total}`;
  };
  return textos;
}
```

## `frontend/src/styles.scss`

```scss
// Estilos globais: tema do Angular Material e classes usadas em todas as telas.
@use '@angular/material' as mat;

html {
  // Para mudar as cores do site inteiro, troque as paletas (ex.: mat.$cyan-palette).
  @include mat.theme(
    (
      color: (
        primary: mat.$orange-palette,
        tertiary: mat.$green-palette,
      ),
      typography: Roboto,
      density: 0,
    )
  );
}

body {
  color-scheme: light;
  background-color: var(--mat-sys-surface);
  color: var(--mat-sys-on-surface);
  font: var(--mat-sys-body-large);
  margin: 0;
}

h1 {
  font: var(--mat-sys-headline-medium);
  margin: 0 0 8px;
}

// A barra de título acompanha os cantos arredondados do card.
mat-card {
  overflow: hidden;
}

// Barras de título dentro dos cards. A barra do topo tem cor própria em app.scss.
mat-toolbar {
  @include mat.toolbar-overrides(
    (
      container-background-color: var(--mat-sys-primary-container),
      container-text-color: var(--mat-sys-on-primary-container),
    )
  );
}

// Ação principal (Salvar, Editar, Sim).
.btn-primary {
  @include mat.button-overrides(
    (
      protected-container-color: var(--mat-sys-primary),
      protected-label-text-color: var(--mat-sys-on-primary),
    )
  );
  @include mat.fab-overrides(
    (
      small-container-color: var(--mat-sys-primary),
      small-foreground-color: var(--mat-sys-on-primary),
    )
  );
}

// Ação de excluir ou cancelar.
.btn-warn {
  @include mat.button-overrides(
    (
      protected-container-color: var(--mat-sys-error),
      protected-label-text-color: var(--mat-sys-on-error),
    )
  );
  @include mat.fab-overrides(
    (
      small-container-color: var(--mat-sys-error),
      small-foreground-color: var(--mat-sys-on-error),
    )
  );
}

// Ação de adicionar.
.btn-accent {
  @include mat.fab-overrides(
    (
      small-container-color: var(--mat-sys-tertiary),
      small-foreground-color: var(--mat-sys-on-tertiary),
    )
  );
}

// Espaço do spinner enquanto a lista carrega.
.carregando {
  display: flex;
  justify-content: center;
  padding: 32px;
}

// Mensagem de lista sem registros.
.lista-vazia {
  text-align: center;
  padding: 32px 16px;
}
```
