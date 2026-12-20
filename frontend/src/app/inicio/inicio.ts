import { Component, computed, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { InstrutorService } from '../instrutores/services/instrutor-service';
import { PerfilService } from '../shared/services/perfil-service';

/** Tela inicial (/inicio): apresenta a área correspondente ao perfil selecionado. */
@Component({
  imports: [RouterLink, MatCardModule, MatButtonModule, MatIconModule],
  selector: 'app-inicio',
  styleUrl: './inicio.scss',
  templateUrl: './inicio.html',
})
export class Inicio {
  private readonly perfilService = inject(PerfilService);
  private readonly instrutorService = inject(InstrutorService);

  protected readonly perfilAtual = this.perfilService.perfilAtual;
  protected readonly instrutorAtual = this.instrutorService.instrutorAtual;

  protected readonly tituloArea = computed(() =>
    this.perfilAtual() === 'INSTRUTOR' ? 'Área do Instrutor' : 'Área do Aluno',
  );
  protected readonly descricaoArea = computed(() =>
    this.perfilAtual() === 'INSTRUTOR'
      ? `Gerencie os cursos associados ao instrutor ${this.instrutorAtual()?.nome ?? 'selecionado'}.`
      : 'Encontre cursos, acompanhe suas matrículas e continue seus estudos de RPG de mesa.',
  );

  /** Os cards levam às telas já existentes; não duplicam funcionalidades. */
  protected readonly cards = computed(() =>
    this.perfilAtual() === 'INSTRUTOR'
      ? [
          {
            titulo: 'Cursos ministrados',
            descricao: 'Consulte e gerencie seus cursos, módulos e aulas.',
            icone: 'school',
            rota: '/cursos',
          },
        ]
      : [
          {
            titulo: 'Catálogo',
            descricao: 'Encontre cursos publicados e matricule-se.',
            icone: 'search',
            rota: '/catalogo',
          },
          {
            titulo: 'Meus cursos',
            descricao: 'Acesse suas aulas, quizzes e acompanhe o progresso.',
            icone: 'menu_book',
            rota: '/meus-cursos',
          },
        ],
  );
}
