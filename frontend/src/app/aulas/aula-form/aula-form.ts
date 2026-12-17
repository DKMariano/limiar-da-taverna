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
import { FormularioService } from '../../shared/form/formulario-service';
import { TipoAulaPipe } from '../../shared/pipes/tipo-aula-pipe';
import { AvisoService } from '../../shared/services/aviso-service';
import { TIPOS_AULA } from '../model/aula';
import { AulaService } from '../services/aula-service';

/**
 * Formulário de aula: cria em /cursos/:cursoId/modulos/:moduloId/aulas/nova e edita em
 * /cursos/:cursoId/modulos/:moduloId/aulas/edit/:id. Segue a mesma estrutura do ModuloForm.
 *
 * O F5 funciona porque todos os ids vêm da URL e a aula é buscada no ngOnInit (RNF21).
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
    TipoAulaPipe,
  ],
  selector: 'app-aula-form',
  styleUrl: './aula-form.scss',
  templateUrl: './aula-form.html',
})
export class AulaForm implements OnInit {
  private readonly aulaService = inject(AulaService);
  private readonly avisoService = inject(AvisoService);
  private readonly router = inject(Router);
  private readonly formBuilder = inject(NonNullableFormBuilder);
  protected readonly formularioService = inject(FormularioService);
  private readonly parametros = inject(ActivatedRoute).snapshot.paramMap;

  /** Id do curso, vindo da URL. Serve para voltar à tela do curso. */
  protected readonly cursoId = this.parametros.get('cursoId')!;

  /** Id do módulo, vindo da URL. Serve para criar a aula no módulo certo. */
  private readonly moduloId = this.parametros.get('moduloId')!;

  /** Id da aula; null quando é uma aula nova. */
  protected readonly id = this.parametros.get('id');

  /** Opções do campo Tipo. Na tela, cada uma passa pelo pipe tipoAula. */
  protected readonly tiposAula = TIPOS_AULA;

  /** Na edição, mostra o spinner até a aula chegar. */
  protected readonly carregando = signal(this.id !== null);

  /** Desativa o botão enquanto salva, para um clique duplo não criar duas aulas. */
  protected readonly salvando = signal(false);

  /** Campos e validações, com os mesmos limites do AulaEntradaDTO do back (RNF20). */
  protected readonly form = this.formBuilder.group({
    titulo: ['', [Validators.required, Validators.maxLength(100)]],
    ordem: this.formBuilder.control<number | null>(null, [
      Validators.required,
      Validators.min(1),
      Validators.pattern('[0-9]+'),
    ]),
    tipo: ['', Validators.required],
    conteudo: ['', [Validators.required, Validators.maxLength(2000)]],
    duracaoMinutos: this.formBuilder.control<number | null>(null, [
      Validators.required,
      Validators.min(1),
      Validators.pattern('[0-9]+'),
    ]),
  });

  /** Na edição, carrega a aula; na criação, o formulário já abre vazio. */
  ngOnInit(): void {
    if (this.id) {
      this.carregarAula(this.id);
    }
  }

  /**
   * Busca a aula e preenche o formulário. Se não existir (404), avisa e volta ao curso.
   *
   * @param id id da aula
   */
  private carregarAula(id: string): void {
    this.aulaService.buscarPorId(id).subscribe({
      next: (aula) => {
        // patchValue usa só os campos que existem no formulário (ignora id e moduloId).
        this.form.patchValue(aula);
        this.carregando.set(false);
      },
      error: (erro) => {
        this.avisoService.erro(erro);
        this.voltarParaCurso();
      },
    });
  }

  /**
   * Salva e volta para a tela do curso. O getRawValue() tem o formato de AulaEntrada.
   *
   * RN04 (ordem única no módulo): o front NÃO verifica ordem repetida; só o back decide.
   * Se ele responder 409 (ou 400), o AvisoService mostra a mensagem do back e o formulário
   * MANTÉM tudo o que foi digitado: só reativa o botão (salvando.set(false)), sem navegar
   * e sem form.reset().
   */
  salvar(): void {
    this.salvando.set(true);
    this.aulaService.salvar(this.moduloId, this.id, this.form.getRawValue()).subscribe({
      next: () => {
        this.avisoService.sucesso('Aula salva.');
        this.voltarParaCurso();
      },
      error: (erro) => {
        this.avisoService.erro(erro);
        this.salvando.set(false);
      },
    });
  }

  /** Volta para /cursos/:cursoId, que busca tudo de novo e já mostra a mudança. */
  private voltarParaCurso(): void {
    this.router.navigate(['/cursos', this.cursoId]);
  }
}
