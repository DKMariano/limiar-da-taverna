import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatToolbarModule } from '@angular/material/toolbar';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Aluno } from './alunos/model/aluno';
import { AlunoService } from './alunos/services/aluno-service';
import { Instrutor } from './instrutores/model/instrutor';
import { InstrutorService } from './instrutores/services/instrutor-service';
import { PerfilService } from './shared/services/perfil-service';
import { AvisoService } from './shared/services/aviso-service';

/**
 * Componente raiz: barra superior, seletor de perfil/pessoa e navegação.
 * O conteúdo da rota atual aparece no <router-outlet>.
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
  private readonly instrutorService = inject(InstrutorService);
  private readonly perfilService = inject(PerfilService);
  private readonly avisoService = inject(AvisoService);
  private readonly router = inject(Router);

  protected readonly alunos = signal<Aluno[]>([]);
  protected readonly instrutores = signal<Instrutor[]>([]);
  protected readonly alunoAtual = this.alunoService.alunoAtual;
  protected readonly instrutorAtual = this.instrutorService.instrutorAtual;
  protected readonly perfilAtual = this.perfilService.perfilAtual;

  /** O menu apresenta apenas as funções do perfil selecionado. */
  protected readonly itensMenu = computed(() =>
    this.perfilAtual() === 'INSTRUTOR'
      ? [
          { rotulo: 'Início', rota: '/inicio', icone: 'home' },
          { rotulo: 'Cursos ministrados', rota: '/cursos', icone: 'school' },
        ]
      : [
          { rotulo: 'Início', rota: '/inicio', icone: 'home' },
          { rotulo: 'Catálogo', rota: '/catalogo', icone: 'search' },
          { rotulo: 'Meus cursos', rota: '/meus-cursos', icone: 'menu_book' },
        ],
  );

  /** Nome e ícone exibidos no botão do seletor. */
  protected readonly nomePerfilAtual = computed(() =>
    this.perfilAtual() === 'INSTRUTOR'
      ? this.instrutorAtual()?.nome ?? 'Selecionar instrutor'
      : this.alunoAtual()?.nome ?? 'Selecionar aluno',
  );
  protected readonly iconePerfilAtual = computed(() =>
    this.perfilAtual() === 'INSTRUTOR' ? 'school' : 'person',
  );

  ngOnInit(): void {
    this.carregarAlunos();
    this.carregarInstrutores();
  }

  /** Busca alunos e restaura a última seleção. */
  carregarAlunos(): void {
    this.alunoService.listar().subscribe({
      next: (alunos) => {
        this.alunos.set(alunos);
        this.alunoService.selecionarInicial(alunos);
      },
      error: (erro) => this.avisoService.erro(erro),
    });
  }

  /** Busca instrutores e restaura a última seleção. */
  carregarInstrutores(): void {
    this.instrutorService.listar().subscribe({
      next: (instrutores) => {
        this.instrutores.set(instrutores);
        this.instrutorService.selecionarInicial(instrutores);
      },
      error: (erro) => this.avisoService.erro(erro),
    });
  }

  /** Seleciona um aluno e abre a Área do Aluno. */
  selecionarAluno(aluno: Aluno): void {
    this.alunoService.selecionar(aluno);
    this.perfilService.selecionar('ALUNO');
    this.router.navigateByUrl('/inicio');
  }

  /** Seleciona um instrutor e abre a Área do Instrutor. */
  selecionarInstrutor(instrutor: Instrutor): void {
    this.instrutorService.selecionar(instrutor);
    this.perfilService.selecionar('INSTRUTOR');
    this.router.navigateByUrl('/inicio');
  }
}
