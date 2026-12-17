/** Curso devolvido pela API (CursoSaidaDTO do back). */
export interface Curso {
  id: number;
  titulo: string;
  descricao: string;
  cargaHoraria: number;
  categoria: string;
  status: string;
  instrutorId: number;
  instrutorNome: string;
}

/** Filtros da lista de cursos. Texto vazio quer dizer "sem filtro". */
export interface FiltroCursos {
  titulo: string;
  categoria: string;
  status: string;
}

/** Valores do enum CategoriaCurso do back. Para mostrar na tela, use o pipe categoria. */
export const CATEGORIAS = ['FUNDAMENTOS', 'MESTRAGEM', 'PERSONAGENS', 'CENARIOS', 'SISTEMAS'];

/** Valores do enum StatusCurso do back. Para mostrar na tela, use o pipe status. */
export const STATUS = ['RASCUNHO', 'PUBLICADO', 'ARQUIVADO'];
