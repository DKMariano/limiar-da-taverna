import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Curso } from '../../cursos/model/curso';
import { Pagina } from '../../shared/model/pagina';

/**
 * Filtros do catálogo. Texto vazio quer dizer "sem filtro".
 * Não há status: o back só devolve cursos PUBLICADOS.
 */
export interface FiltroCatalogo {
  titulo: string;
  categoria: string;
}

/** Chamadas HTTP de /api/catalogo. Os componentes nunca usam o HttpClient direto (RNF15). */
@Service()
export class CatalogoService {
  private readonly API = '/api/catalogo';
  private readonly httpClient = inject(HttpClient);

  /**
   * Busca uma página de cursos publicados. O filtro é feito no banco, pelo back.
   *
   * @param filtro título e categoria (texto vazio = sem filtro)
   * @param pagina número da página, começando em 0
   * @param tamanho quantidade de cursos por página (máximo 50 no back)
   * @returns página de cursos PUBLICADOS em ordem de título
   */
  listar(filtro: FiltroCatalogo, pagina: number, tamanho: number): Observable<Pagina<Curso>> {
    return this.httpClient.get<Pagina<Curso>>(this.API, {
      params: { ...filtro, pagina, tamanho },
    });
  }
}
