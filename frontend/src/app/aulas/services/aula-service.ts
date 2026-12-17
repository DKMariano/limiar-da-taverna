import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Aula, AulaEntrada } from '../model/aula';

/**
 * Chamadas HTTP de aulas. Os componentes nunca usam o HttpClient direto (RNF15).
 *
 * O API é só '/api' porque os endereços começam de dois jeitos:
 * /modulos/{moduloId}/aulas (listar e criar) e /aulas/{id} (buscar, editar e excluir).
 */
@Service()
export class AulaService {
  private readonly API = '/api';
  private readonly httpClient = inject(HttpClient);

  /**
   * Busca as aulas de um módulo.
   *
   * @param moduloId id do módulo
   * @returns aulas do módulo, em ordem
   */
  listarPorModulo(moduloId: number): Observable<Aula[]> {
    return this.httpClient.get<Aula[]>(`${this.API}/modulos/${moduloId}/aulas`);
  }

  /**
   * Busca uma aula, para preencher o formulário de edição.
   *
   * @param id id da aula, vindo da URL
   * @returns aula encontrada; se não existir, o back responde 404
   */
  buscarPorId(id: string): Observable<Aula> {
    return this.httpClient.get<Aula>(`${this.API}/aulas/${id}`);
  }

  /**
   * Cria uma aula no módulo (POST) ou atualiza uma existente (PUT).
   * RN04: se a ordem já existir no módulo, o back responde 409; o front não verifica.
   *
   * @param moduloId id do módulo, vindo da URL; usado só para criar
   * @param id id da aula na edição; null para criar
   * @param aula dados do formulário
   * @returns aula salva
   */
  salvar(moduloId: string, id: string | null, aula: AulaEntrada): Observable<Aula> {
    if (id) {
      return this.httpClient.put<Aula>(`${this.API}/aulas/${id}`, aula);
    }
    return this.httpClient.post<Aula>(`${this.API}/modulos/${moduloId}/aulas`, aula);
  }

  /**
   * Exclui a aula. Se algum aluno já concluiu a aula, o back responde 409.
   *
   * @param id id da aula
   * @returns conclui sem conteúdo (204)
   */
  excluir(id: number): Observable<void> {
    return this.httpClient.delete<void>(`${this.API}/aulas/${id}`);
  }
}
