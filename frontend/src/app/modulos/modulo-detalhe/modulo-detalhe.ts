import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { Router, RouterLink } from '@angular/router';
import { AulasLista } from '../../aulas/aulas-lista/aulas-lista';
import { Aula } from '../../aulas/model/aula';
import { AulaService } from '../../aulas/services/aula-service';
import { AvisoService } from '../../shared/services/aviso-service';
import { Modulo } from '../model/modulo';

/** Um módulo mostrado como card, com a tabela das suas aulas e as ações de cada uma. */
@Component({
  imports: [RouterLink, MatCardModule, MatButtonModule, MatProgressSpinnerModule, AulasLista],
  selector: 'app-modulo-detalhe',
  styleUrl: './modulo-detalhe.scss',
  templateUrl: './modulo-detalhe.html',
})
export class ModuloDetalhe implements OnInit {
  private readonly aulaService = inject(AulaService);
  private readonly avisoService = inject(AvisoService);
  private readonly router = inject(Router);

  /** Módulo recebido da página. */
  readonly modulo = input.required<Modulo>();

  /** Avisa a página quando o usuário clica em Excluir módulo (quem exclui módulo é a CursoDetalhe). */
  readonly excluir = output<Modulo>();

  /** Aulas deste módulo; null enquanto carrega (aparece o spinner). */
  protected readonly aulas = signal<Aula[] | null>(null);

  /** Carrega as aulas quando o card aparece na tela. */
  ngOnInit(): void {
    this.carregarAulas();
  }

  /** Busca no back as aulas do módulo. Chamado também depois de excluir uma aula. */
  carregarAulas(): void {
    this.aulas.set(null);
    this.aulaService.listarPorModulo(this.modulo().id).subscribe({
      next: (aulas) => this.aulas.set(aulas),
      error: (erro) => {
        // Lista vazia no lugar do spinner, para o card não ficar carregando para sempre.
        this.aulas.set([]);
        this.avisoService.erroAoCarregar(erro);
      },
    });
  }

  /**
   * Abre o formulário de edição da aula.
   *
   * @param aula aula da linha clicada
   */
  editarAula(aula: Aula): void {
    this.router.navigate([
      '/cursos',
      this.modulo().cursoId,
      'modulos',
      this.modulo().id,
      'aulas',
      'edit',
      aula.id,
    ]);
  }

  /**
   * Exclui a aula, depois da confirmação.
   * A aula já concluída é verificada no back; aqui só mostramos a mensagem do 409.
   *
   * @param aula aula da linha clicada
   */
  excluirAula(aula: Aula): void {
    this.avisoService
      .confirmar(`Deseja realmente excluir a aula "${aula.titulo}"?`)
      .subscribe((confirmou) => {
        if (!confirmou) {
          return;
        }
        this.aulaService.excluir(aula.id).subscribe({
          next: () => {
            this.avisoService.sucesso('Aula excluída.');
            this.carregarAulas();
          },
          error: (erro) => this.avisoService.erro(erro),
        });
      });
  }
}
