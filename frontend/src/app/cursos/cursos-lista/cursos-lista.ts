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
  readonly detalhar = output<Curso>();
  readonly editar = output<Curso>();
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
