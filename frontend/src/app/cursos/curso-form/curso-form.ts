import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';
import { MatToolbarModule } from '@angular/material/toolbar';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Instrutor } from '../../instrutores/model/instrutor';
import { InstrutorService } from '../../instrutores/services/instrutor-service';
import { PerfilService } from '../../shared/services/perfil-service';
import { FormularioService } from '../../shared/form/formulario-service';
import { CategoriaPipe } from '../../shared/pipes/categoria-pipe';
import { AvisoService } from '../../shared/services/aviso-service';
import { CATEGORIAS } from '../model/curso';
import { CursoService } from '../services/curso-service';

/**
 * Formulário de curso: cria em /cursos/novo e edita em /cursos/edit/:id.
 * É o molde dos outros formulários.
 */
@Component({
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatToolbarModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    CategoriaPipe,
  ],
  selector: 'app-curso-form',
  styleUrl: './curso-form.scss',
  templateUrl: './curso-form.html',
})
export class CursoForm implements OnInit {
  private readonly cursoService = inject(CursoService);
  private readonly instrutorService = inject(InstrutorService);
  private readonly perfilService = inject(PerfilService);
  private readonly avisoService = inject(AvisoService);
  private readonly router = inject(Router);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  protected readonly formularioService = inject(FormularioService);

  /** Id que veio na URL; null quando é um curso novo. */
  protected readonly id = inject(ActivatedRoute).snapshot.paramMap.get('id');

  protected readonly categorias = CATEGORIAS;
  protected readonly instrutores = signal<Instrutor[]>([]);
  protected readonly perfilInstrutor = () => this.perfilService.perfilAtual() === 'INSTRUTOR';

  /** Na edição, mostra o spinner até o curso chegar. */
  protected readonly carregando = signal(this.id !== null);

  /** Desativa o botão enquanto salva, para um clique duplo não criar dois cursos. */
  protected readonly salvando = signal(false);

  /** Campos e validações, com os mesmos limites do CursoEntradaDTO do back (RNF20). */
  protected readonly form = this.formBuilder.group({
    titulo: ['', [Validators.required, Validators.maxLength(100)]],
    descricao: ['', [Validators.required, Validators.maxLength(1000)]],
    cargaHoraria: this.formBuilder.control<number | null>(null, [
      Validators.required,
      Validators.min(1),
      Validators.pattern('[0-9]+'),
    ]),
    categoria: ['', Validators.required],
    instrutorId: this.formBuilder.control<number | null>(null, Validators.required),
  });

  /** Carrega os instrutores do campo de seleção e, na edição, o curso. */
  ngOnInit(): void {
    this.instrutorService.listar().subscribe({
      next: (instrutores) => {
        this.instrutores.set(instrutores);

        // Na Área do Instrutor, o curso fica associado ao perfil selecionado.
        // O campo continua disponível na área geral/administrativa já existente.
        if (this.perfilService.perfilAtual() === 'INSTRUTOR' && !this.instrutorService.instrutorAtual()) {
          this.instrutorService.selecionarInicial(instrutores);
        }
        const instrutorAtual = this.instrutorService.instrutorAtual();
        if (this.perfilService.perfilAtual() === 'INSTRUTOR' && instrutorAtual) {
          if (!this.id) {
            this.form.controls.instrutorId.setValue(instrutorAtual.id);
          }
          this.form.controls.instrutorId.disable();
        }
      },
      error: (erro) => this.avisoService.erro(erro),
    });
    if (this.id) {
      this.carregarCurso(this.id);
    }
  }

  /**
   * Busca o curso e preenche o formulário. Como o id vem da URL, funciona também
   * ao recarregar a página ou abrir o endereço direto (RNF21).
   *
   * @param id id do curso
   */
  private carregarCurso(id: string): void {
    this.cursoService.buscarPorId(id).subscribe({
      next: (curso) => {
        // patchValue usa só os campos que existem no formulário (ignora id, status e instrutorNome).
        this.form.patchValue(curso);
        this.carregando.set(false);
      },
      error: (erro) => {
        this.avisoService.erro(erro);
        this.voltarParaLista();
      },
    });
  }

  /** Salva e volta para a lista. Se o back recusar, mostra a mensagem e mantém o que foi digitado. */
  salvar(): void {
    this.salvando.set(true);
    this.cursoService.salvar(this.id, this.form.getRawValue()).subscribe({
      next: () => {
        this.avisoService.sucesso('Curso salvo.');
        this.voltarParaLista();
      },
      error: (erro) => {
        this.avisoService.erro(erro);
        this.salvando.set(false);
      },
    });
  }

  /** Volta para a lista, que busca os cursos de novo e já mostra a mudança. */
  private voltarParaLista(): void {
    this.router.navigate(['/cursos']);
  }
}
