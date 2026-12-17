/** Progresso do aluno em uma matrícula, calculado pelo back-end. */
export interface Progresso {
  matriculaId: number;
  aulasConcluidas: number;
  totalAulas: number;
  progresso: number;
}
