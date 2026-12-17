import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Pagina } from '../../shared/model/pagina';
import { Curso, FiltroCursos } from '../model/curso';

/** Chamadas HTTP de /api/cursos. Os componentes nunca usam o HttpClient direto (RNF15). */
@Service()
export class CursoService {
  private readonly API = '/api/cursos';
  private readonly httpClient = inject(HttpClient);

  /**
   * Busca uma página de cursos. O filtro é feito no banco, pelo back.
   *
   * @param filtro título, categoria e status (texto vazio = sem filtro)
   * @param pagina número da página, começando em 0
   * @param tamanho quantidade de cursos por página
   * @returns página de cursos em ordem de título
   */
  listar(filtro: FiltroCursos, pagina: number, tamanho: number): Observable<Pagina<Curso>> {
    return this.httpClient.get<Pagina<Curso>>(this.API, {
      params: { ...filtro, pagina, tamanho },
    });
  }

  /**
   * Muda o status do curso. É um endereço separado porque o PUT do curso não aceita status (RNF27).
   *
   * @param id id do curso
   * @param status RASCUNHO, PUBLICADO ou ARQUIVADO
   * @returns curso atualizado
   */
  alterarStatus(id: number, status: string): Observable<Curso> {
    return this.httpClient.put<Curso>(`${this.API}/${id}/status`, { status });
  }

  /**
   * Exclui o curso. Se houver matrícula, o back responde 409 (RN04).
   *
   * @param id id do curso
   * @returns conclui sem conteúdo (204)
   */
  excluir(id: number): Observable<void> {
    return this.httpClient.delete<void>(`${this.API}/${id}`);
  }
}
