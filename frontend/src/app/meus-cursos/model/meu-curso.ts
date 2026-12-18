/** Dados de um curso matriculado do aluno. */
export interface MeuCurso {
  matriculaId: number;
  cursoId: number;
  cursoTitulo: string;
  dataMatricula: string;
  progresso: number;
  situacao: string;
}
