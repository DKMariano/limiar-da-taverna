import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Progresso } from '../model/progresso';

/** Serviço para consultar e atualizar o progresso das aulas do aluno. */
@Service()
export class ProgressoService {
  private readonly API = '/api/matriculas';
  private readonly httpClient = inject(HttpClient);

  /**
   * Lista os ids das aulas já concluídas na matrícula.
   *
   * @param matriculaId id da matrícula
   * @returns lista de ids de aulas concluídas
   */
  listarConcluidas(matriculaId: string): Observable<number[]> {
    return this.httpClient.get<number[]>(`${this.API}/${matriculaId}/aulas-concluidas`);
  }

  /**
   * Marca uma aula como concluída e devolve o novo percentual de progresso.
   *
   * @param matriculaId id da matrícula
   * @param aulaId id da aula concluída
   * @returns progresso atualizado da matrícula
   */
  marcarConcluida(matriculaId: string, aulaId: number): Observable<Progresso> {
    return this.httpClient.post<Progresso>(`${this.API}/${matriculaId}/aulas-concluidas`, {
      aulaId,
    });
  }
}
