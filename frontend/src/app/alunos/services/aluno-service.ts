import { HttpClient } from '@angular/common/http';
import { Service, inject, signal } from '@angular/core';
import { Observable } from 'rxjs';
import { Aluno } from '../model/aluno';

/**
 * Consulta de alunos e guarda do "aluno atual".
 *
 * O sistema não tem login: o aluno é escolhido na barra superior. Como o service é um
 * objeto único na aplicação, qualquer tela que o injetar enxerga o mesmo aluno atual.
 */
@Service()
export class AlunoService {
  private readonly API = '/api/alunos';
  private readonly httpClient = inject(HttpClient);

  private readonly alunoSelecionado = signal<Aluno | null>(null);

  /** Aluno atual, só para leitura (null enquanto a lista não carrega). Muda apenas por selecionar(). */
  readonly alunoAtual = this.alunoSelecionado.asReadonly();

  /**
   * Busca todos os alunos, em ordem alfabética.
   *
   * @returns lista de alunos
   */
  listar(): Observable<Aluno[]> {
    return this.httpClient.get<Aluno[]>(this.API);
  }

  /**
   * Define o aluno atual. As telas que leem alunoAtual() são atualizadas sozinhas.
   *
   * @param aluno aluno escolhido na barra superior
   */
  selecionar(aluno: Aluno): void {
    this.alunoSelecionado.set(aluno);
    localStorage.setItem('alunoId', String(aluno.id));
  }

  /**
   * Escolhe o aluno ao abrir o site: o último selecionado neste navegador ou, se não houver,
   * o primeiro da lista. Sem isso, o F5 trocaria o aluno no meio da Sala de aula.
   *
   * @param alunos lista carregada da API
   */
  selecionarInicial(alunos: Aluno[]): void {
    const idSalvo = Number(localStorage.getItem('alunoId'));
    const inicial = alunos.find((aluno) => aluno.id === idSalvo) ?? alunos[0];
    if (inicial) {
      this.selecionar(inicial);
    }
  }
}
