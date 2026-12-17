import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Modulo, ModuloEntrada } from '../model/modulo';

/**
 * Chamadas HTTP de módulos. Os componentes nunca usam o HttpClient direto (RNF15).
 *
 * O API é só '/api' porque os endereços começam de dois jeitos:
 * /cursos/{cursoId}/modulos (listar e criar) e /modulos/{id} (buscar, editar e excluir).
 */
@Service()
export class ModuloService {
  private readonly API = '/api';
  private readonly httpClient = inject(HttpClient);

  /**
   * Busca os módulos de um curso.
   *
   * @param cursoId id do curso
   * @returns módulos do curso, em ordem
   */
  listarPorCurso(cursoId: number): Observable<Modulo[]> {
    return this.httpClient.get<Modulo[]>(`${this.API}/cursos/${cursoId}/modulos`);
  }

  /**
   * Busca um módulo, para preencher o formulário de edição.
   *
   * @param id id do módulo, vindo da URL
   * @returns módulo encontrado; se não existir, o back responde 404
   */
  buscarPorId(id: string): Observable<Modulo> {
    return this.httpClient.get<Modulo>(`${this.API}/modulos/${id}`);
  }

  /**
   * Cria um módulo no curso (POST) ou atualiza um existente (PUT).
   *
   * @param cursoId id do curso, vindo da URL; usado só para criar
   * @param id id do módulo na edição; null para criar
   * @param modulo dados do formulário
   * @returns módulo salvo
   */
  salvar(cursoId: string, id: string | null, modulo: ModuloEntrada): Observable<Modulo> {
    if (id) {
      return this.httpClient.put<Modulo>(`${this.API}/modulos/${id}`, modulo);
    }
    return this.httpClient.post<Modulo>(`${this.API}/cursos/${cursoId}/modulos`, modulo);
  }

  /**
   * Exclui o módulo junto com as aulas. Se houver aula concluída ou quiz respondido,
   * o back responde 409; quem mostra a mensagem é o AvisoService.
   *
   * @param id id do módulo
   * @returns conclui sem conteúdo (204)
   */
  excluir(id: number): Observable<void> {
    return this.httpClient.delete<void>(`${this.API}/modulos/${id}`);
  }
}
