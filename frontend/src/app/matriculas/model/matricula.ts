/** Matrícula devolvida pela API (MatriculaSaidaDTO do back). A data vem como texto ISO (ex.: "2026-12-17"). */
export interface Matricula {
  id: number;
  alunoId: number;
  alunoNome: string;
  cursoId: number;
  cursoTitulo: string;
  dataMatricula: string;
}

/** Corpo do POST (MatriculaEntradaDTO do back). Só os ids: id e data são do sistema (RNF27). */
export interface MatriculaEntrada {
  alunoId: number;
  cursoId: number;
}
