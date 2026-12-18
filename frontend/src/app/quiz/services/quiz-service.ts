import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Questao, RespostaQuestao, ResultadoQuiz } from '../model/questao';

/** Serviço de consultas e envio de respostas do quiz. */
@Service()
export class QuizService {
  private readonly API = '/api';
  private readonly httpClient = inject(HttpClient);

  /**
   * Busca as questões de um módulo.
   *
   * @param moduloId id do módulo
   * @returns lista de questões do quiz
   */
  listarQuestoes(moduloId: number): Observable<Questao[]> {
    return this.httpClient.get<Questao[]>(`${this.API}/modulos/${moduloId}/questoes`);
  }

  /**
   * Envia as respostas do aluno para correção no servidor.
   *
   * @param matriculaId id da matrícula
   * @param moduloId id do módulo
   * @param respostas respostas marcadas pelo aluno
   * @returns resultado com acertos, nota e aprovação
   */
  corrigir(
    matriculaId: string,
    moduloId: number,
    respostas: RespostaQuestao[],
  ): Observable<ResultadoQuiz> {
    return this.httpClient.post<ResultadoQuiz>(
      `${this.API}/matriculas/${matriculaId}/resultados-quiz`,
      { moduloId, respostas },
    );
  }
}
