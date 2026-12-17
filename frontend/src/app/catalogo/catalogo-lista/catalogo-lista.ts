import { Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { CategoriaPipe } from '../../shared/pipes/categoria-pipe';
import { Curso } from '../../cursos/model/curso';

/**
 * Cards dos cursos do catálogo. Só mostra os dados e avisa a página quando "Matricular" é clicado;
 * quem chama o service é a página Catalogo.
 */
@Component({
  imports: [MatCardModule, MatButtonModule, CategoriaPipe],
  selector: 'app-catalogo-lista',
  styleUrl: './catalogo-lista.scss',
  templateUrl: './catalogo-lista.html',
})
export class CatalogoLista {
  /** Cursos recebidos da página. */
  readonly cursos = input.required<Curso[]>();

  /** true desativa os botões: sem aluno atual (back desligado) ou matrícula em andamento. */
  readonly bloqueado = input<boolean>(false);

  /** Avisa a página: leva o curso do card clicado. */
  readonly matricular = output<Curso>();
}
