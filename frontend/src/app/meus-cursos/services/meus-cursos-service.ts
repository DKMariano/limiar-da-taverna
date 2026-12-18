import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { MeuCurso } from '../model/meu-curso';

/** Serviço de consultas das matrículas do aluno. */
@Service()
export class MeusCursosService {
  private readonly API = '/api/alunos';
  private readonly httpClient = inject(HttpClient);

  /**
   * Busca os cursos em que o aluno está matriculado.
   *
   * @param alunoId id do aluno
   * @returns lista de cursos do aluno
   */
  listar(alunoId: number): Observable<MeuCurso[]> {
    return this.httpClient.get<MeuCurso[]>(`${this.API}/${alunoId}/matriculas`);
  }

  /**
   * Procura uma matrícula específica dentro da lista do aluno.
   *
   * @param alunoId id do aluno
   * @param matriculaId id da matrícula
   * @returns matrícula encontrada ou undefined
   */
  buscarMatricula(alunoId: number, matriculaId: string): Observable<MeuCurso | undefined> {
    return this.listar(alunoId).pipe(
      map((lista) => lista.find((item) => item.matriculaId === Number(matriculaId))),
    );
  }
}
