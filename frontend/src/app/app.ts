import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatToolbarModule } from '@angular/material/toolbar';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Aluno } from './alunos/model/aluno';
import { AlunoService } from './alunos/services/aluno-service';
import { AvisoService } from './shared/services/aviso-service';

/**
 * Componente raiz: barra superior (navegação e aluno atual), presente em todas as telas.
 * A tela da rota atual aparece no <router-outlet>.
 */
@Component({
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatToolbarModule,
    MatButtonModule,
    MatIconModule,
    MatMenuModule,
  ],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App implements OnInit {
  private readonly alunoService = inject(AlunoService);
  private readonly avisoService = inject(AvisoService);

  /** Itens do menu. Tela nova: crie a rota em app.routes.ts e acrescente uma linha aqui. */
  protected readonly itensMenu = [
    { rotulo: 'Início', rota: '/inicio', icone: 'home' },
    { rotulo: 'Cursos', rota: '/cursos', icone: 'school' },
    { rotulo: 'Catálogo', rota: '/catalogo', icone: 'search' },
    { rotulo: 'Meus cursos', rota: '/meus-cursos', icone: 'menu_book' },
  ];

  protected readonly alunos = signal<Aluno[]>([]);
  protected readonly alunoAtual = this.alunoService.alunoAtual;

  /** Carrega os alunos assim que a aplicação abre. */
  ngOnInit(): void {
    this.carregarAlunos();
  }

  /**
   * Busca os alunos e define o aluno atual.
   * Com o back desligado, avisa o usuário; o menu do aluno oferece "Tentar novamente".
   */
  carregarAlunos(): void {
    this.alunoService.listar().subscribe({
      next: (alunos) => {
        this.alunos.set(alunos);
        this.alunoService.selecionarInicial(alunos);
      },
      error: (erro) => this.avisoService.erro(erro),
    });
  }

  /**
   * Troca o aluno atual.
   *
   * @param aluno aluno clicado no menu
   */
  selecionarAluno(aluno: Aluno): void {
    this.alunoService.selecionar(aluno);
  }
}
