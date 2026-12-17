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

/**
 * Campos do formulário, enviados no POST e no PUT (CursoEntradaDTO do back).
 * Não tem id nem status: são controlados pelo sistema (RNF27).
 * Os números ficam null enquanto o campo não é preenchido.
 */
export interface CursoEntrada {
  titulo: string;
  descricao: string;
  cargaHoraria: number | null;
  categoria: string;
  instrutorId: number | null;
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
