import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Pagina } from '../../shared/model/pagina';
import { Curso, CursoEntrada, FiltroCursos } from '../model/curso';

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
  listar(
    filtro: FiltroCursos,
    pagina: number,
    tamanho: number,
    instrutorId?: number,
  ): Observable<Pagina<Curso>> {
    return this.httpClient.get<Pagina<Curso>>(this.API, {
      params: { ...filtro, pagina, tamanho, ...(instrutorId !== undefined ? { instrutorId } : {}) },
    });
  }

  /**
   * Busca um curso, para preencher o formulário de edição.
   *
   * @param id id do curso, vindo da URL
   * @returns curso encontrado; se não existir, o back responde 404
   */
  buscarPorId(id: string): Observable<Curso> {
    return this.httpClient.get<Curso>(`${this.API}/${id}`);
  }

  /**
   * Cria um curso (POST) ou atualiza um existente (PUT).
   *
   * @param id id do curso na edição; null para criar
   * @param curso dados do formulário
   * @returns curso salvo
   */
  salvar(id: string | null, curso: CursoEntrada): Observable<Curso> {
    if (id) {
      return this.httpClient.put<Curso>(`${this.API}/${id}`, curso);
    }
    return this.httpClient.post<Curso>(this.API, curso);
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
