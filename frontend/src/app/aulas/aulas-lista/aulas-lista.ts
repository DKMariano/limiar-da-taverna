import { Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { TipoAulaPipe } from '../../shared/pipes/tipo-aula-pipe';
import { Aula } from '../model/aula';

/**
 * Tabela de aulas de um módulo. Só mostra os dados e avisa o módulo quando um botão é clicado;
 * quem chama o service é o ModuloDetalhe.
 */
@Component({
  imports: [MatTableModule, MatButtonModule, MatIconModule, TipoAulaPipe],
  selector: 'app-aulas-lista',
  styleUrl: './aulas-lista.scss',
  templateUrl: './aulas-lista.html',
})
export class AulasLista {
  /** Aulas recebidas do módulo. */
  readonly aulas = input.required<Aula[]>();

  /** Avisos para o módulo: cada um leva a aula da linha clicada. */
  readonly editar = output<Aula>();
  readonly excluir = output<Aula>();

  /** Colunas, na ordem em que aparecem. Coluna nova: crie o matColumnDef no HTML e inclua o nome aqui. */
  protected readonly colunas = ['ordem', 'titulo', 'tipo', 'duracaoMinutos', 'acoes'];
}
