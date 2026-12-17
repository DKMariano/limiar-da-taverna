import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Instrutor } from '../model/instrutor';

/** Consulta de instrutores, usada no campo de seleção do formulário de curso. */
@Service()
export class InstrutorService {
  private readonly API = '/api/instrutores';
  private readonly httpClient = inject(HttpClient);

  /**
   * Busca todos os instrutores, em ordem alfabética.
   *
   * @returns lista de instrutores
   */
  listar(): Observable<Instrutor[]> {
    return this.httpClient.get<Instrutor[]>(this.API);
  }
}
