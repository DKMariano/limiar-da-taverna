/**
 * Uma página de resultados (PaginaDTO do back).
 * O <T> é o tipo dos itens: Pagina<Curso> é uma página de cursos.
 */
export interface Pagina<T> {
  conteudo: T[];
  pagina: number;
  tamanho: number;
  totalElementos: number;
  totalPaginas: number;
}
