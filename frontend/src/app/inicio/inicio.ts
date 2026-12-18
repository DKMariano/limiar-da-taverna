import { Component } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';

/** Tela inicial (/inicio): um card de acesso para cada funcionalidade. */
@Component({
  imports: [RouterLink, MatCardModule, MatButtonModule, MatIconModule],
  selector: 'app-inicio',
  styleUrl: './inicio.scss',
  templateUrl: './inicio.html',
})
export class Inicio {
  /**
   * Cards da tela, na ordem em que aparecem.
   * Com a rota vazia, o card mostra "Em breve"; quando a tela ficar pronta, basta preencher a rota.
   */
  protected readonly cards = [
    {
      titulo: 'Cursos',
      descricao: 'Cadastre, edite, publique e arquive os cursos da escola.',
      icone: 'school',
      rota: '/cursos',
    },
    {
      titulo: 'Catálogo',
      descricao: 'Encontre um curso publicado e matricule o aluno atual.',
      icone: 'search',
      rota: '/catalogo',
    },
    {
      titulo: 'Meus cursos',
      descricao: 'Assista às aulas, faça os quizzes e acompanhe o progresso.',
      icone: 'menu_book',
      rota: '/meus-cursos',
    },
  ];
}
