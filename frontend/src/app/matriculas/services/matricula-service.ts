import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Matricula, MatriculaEntrada } from '../model/matricula';

/** Chamadas HTTP de /api/matriculas. Os componentes nunca usam o HttpClient direto (RNF15). */
@Service()
export class MatriculaService {
  private readonly API = '/api/matriculas';
  private readonly httpClient = inject(HttpClient);

  /**
   * Matricula o aluno no curso. A RN01 (curso PUBLICADO e matrícula única) é verificada no back,
   * que responde 409; o front só mostra a mensagem.
   *
   * @param alunoId id do aluno
   * @param cursoId id do curso
   * @returns matrícula criada (201)
   */
  matricular(alunoId: number, cursoId: number): Observable<Matricula> {
    const corpo: MatriculaEntrada = { alunoId, cursoId };
    return this.httpClient.post<Matricula>(this.API, corpo);
  }
}
