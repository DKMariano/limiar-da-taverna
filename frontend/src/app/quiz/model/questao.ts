/** Questão do quiz enviada pela API, sem a resposta correta. */
export interface Questao {
  id: number;
  enunciado: string;
  alternativaA: string;
  alternativaB: string;
  alternativaC: string;
  alternativaD: string;
}

/** Resposta selecionada pelo aluno para uma questão. */
export interface RespostaQuestao {
  questaoId: number;
  alternativa: string;
}

/** Resultado da correção do quiz devolvido pela API. */
export interface ResultadoQuiz {
  matriculaId: number;
  moduloId: number;
  acertos: number;
  totalQuestoes: number;
  nota: number;
  aprovado: boolean;
}
