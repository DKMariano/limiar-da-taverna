import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatToolbarModule } from '@angular/material/toolbar';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormularioService } from '../../shared/form/formulario-service';
import { AvisoService } from '../../shared/services/aviso-service';
import { ModuloService } from '../services/modulo-service';

/**
 * Formulário de módulo: cria em /cursos/:cursoId/modulos/novo e edita em
 * /cursos/:cursoId/modulos/edit/:id. É uma cópia enxuta do CursoForm.
 *
 * O F5 funciona porque o id e o cursoId vêm da URL e o módulo é buscado no ngOnInit (RNF21).
 */
@Component({
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatToolbarModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatProgressSpinnerModule,
  ],
  selector: 'app-modulo-form',
  styleUrl: './modulo-form.scss',
  templateUrl: './modulo-form.html',
})
export class ModuloForm implements OnInit {
  private readonly moduloService = inject(ModuloService);
  private readonly avisoService = inject(AvisoService);
  private readonly router = inject(Router);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  protected readonly formularioService = inject(FormularioService);
  private readonly parametros = inject(ActivatedRoute).snapshot.paramMap;

  /** Id do curso, vindo da URL. Serve para criar o módulo e para voltar à tela do curso. */
  protected readonly cursoId = this.parametros.get('cursoId')!;

  /** Id do módulo; null quando é um módulo novo. */
  protected readonly id = this.parametros.get('id');

  /** Na edição, mostra o spinner até o módulo chegar. */
  protected readonly carregando = signal(this.id !== null);

  /** Desativa o botão enquanto salva, para um clique duplo não criar dois módulos. */
  protected readonly salvando = signal(false);

  /** Campos e validações, com os mesmos limites do ModuloEntradaDTO do back (RNF20). */
  protected readonly form = this.formBuilder.group({
    titulo: ['', [Validators.required, Validators.maxLength(100)]],
    ordem: this.formBuilder.control<number | null>(null, [
      Validators.required,
      Validators.min(1),
      Validators.pattern('[0-9]+'),
    ]),
  });

  /** Na edição, carrega o módulo; na criação, o formulário já abre vazio. */
  ngOnInit(): void {
    if (this.id) {
      this.carregarModulo(this.id);
    }
  }

  /**
   * Busca o módulo e preenche o formulário. Se não existir (404), avisa e volta ao curso.
   *
   * @param id id do módulo
   */
  private carregarModulo(id: string): void {
    this.moduloService.buscarPorId(id).subscribe({
      next: (modulo) => {
        // patchValue usa só os campos que existem no formulário (ignora id e cursoId).
        this.form.patchValue(modulo);
        this.carregando.set(false);
      },
      error: (erro) => {
        this.avisoService.erro(erro);
        this.voltarParaCurso();
      },
    });
  }

  /**
   * Salva e volta para a tela do curso. Se o back recusar, mostra a mensagem e mantém
   * o que foi digitado. O getRawValue() tem o formato de ModuloEntrada.
   */
  salvar(): void {
    this.salvando.set(true);
    this.moduloService.salvar(this.cursoId, this.id, this.form.getRawValue()).subscribe({
      next: () => {
        this.avisoService.sucesso('Módulo salvo.');
        this.voltarParaCurso();
      },
      error: (erro) => {
        this.avisoService.erro(erro);
        this.salvando.set(false);
      },
    });
  }

  /** Volta para /cursos/:cursoId, que busca os módulos de novo e já mostra a mudança. */
  private voltarParaCurso(): void {
    this.router.navigate(['/cursos', this.cursoId]);
  }
}
