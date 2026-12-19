import { HttpClient } from '@angular/common/http';
import { Service, inject, signal } from '@angular/core';
import { Observable } from 'rxjs';
import { Instrutor } from '../model/instrutor';

/** Consulta de instrutores, usada no campo de seleção do formulário de curso. */
@Service()
export class InstrutorService {
  private readonly API = '/api/instrutores';
  private readonly httpClient = inject(HttpClient);

  private readonly instrutorSelecionado = signal<Instrutor | null>(null);

  /** Instrutor atual, compartilhado entre as telas. */
  readonly instrutorAtual = this.instrutorSelecionado.asReadonly();

  /**
   * Busca todos os instrutores, em ordem alfabética.
   *
   * @returns lista de instrutores
   */
  listar(): Observable<Instrutor[]> {
    return this.httpClient.get<Instrutor[]>(this.API);
  }

  /** Define o instrutor selecionado no cabeçalho. */
  selecionar(instrutor: Instrutor): void {
    this.instrutorSelecionado.set(instrutor);
    localStorage.setItem('instrutorId', String(instrutor.id));
  }

  /** Restaura o último instrutor selecionado ou usa o primeiro da lista. */
  selecionarInicial(instrutores: Instrutor[]): void {
    const idSalvo = Number(localStorage.getItem('instrutorId'));
    const inicial = instrutores.find((instrutor) => instrutor.id === idSalvo) ?? instrutores[0];
    if (inicial) {
      this.selecionar(inicial);
    }
  }
}
