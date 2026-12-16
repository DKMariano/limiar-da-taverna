import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatToolbarModule } from '@angular/material/toolbar';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Aluno } from './alunos/model/aluno';
import { AlunoService } from './alunos/services/aluno-service';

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
  private readonly snackBar = inject(MatSnackBar);

  /** Itens do menu. Tela nova: crie a rota em app.routes.ts e acrescente uma linha aqui. */
  protected readonly itensMenu = [
    { rotulo: 'Início', rota: '/inicio', icone: 'home' },
    { rotulo: 'Cursos', rota: '/cursos', icone: 'school' },
  ];

  protected readonly alunos = signal<Aluno[]>([]);
  protected readonly alunoAtual = this.alunoService.alunoAtual;

  /** Carrega os alunos assim que a aplicação abre. */
  ngOnInit(): void {
    this.carregarAlunos();
  }

  /**
   * Busca os alunos e deixa o primeiro como aluno atual.
   * Com o back desligado, avisa o usuário; o menu do aluno oferece "Tentar novamente".
   */
  carregarAlunos(): void {
    this.alunoService.listar().subscribe({
      next: (alunos) => {
        this.alunos.set(alunos);
        if (alunos.length > 0) {
          this.alunoService.selecionar(alunos[0]);
        }
      },
      error: () =>
        this.snackBar.open(
          'Não foi possível carregar os alunos. Verifique se o servidor está ligado.',
          'X',
          { duration: 5000 },
        ),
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
