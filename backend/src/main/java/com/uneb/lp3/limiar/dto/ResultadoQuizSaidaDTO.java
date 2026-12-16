package com.uneb.lp3.limiar.dto;

/**
 * Resultado da correção de um quiz, devolvido pela API (RF06). Todos os valores são
 * calculados no back-end (RNF27).
 *
 * @param matriculaId   id da matrícula do aluno
 * @param moduloId      id do módulo do quiz
 * @param acertos       quantidade de questões acertadas
 * @param totalQuestoes quantidade de questões do quiz
 * @param nota          percentual de acertos, de 0 a 100
 * @param aprovado      {@code true} se a nota for maior ou igual a 70 (definido no QuizService)
 */
public record ResultadoQuizSaidaDTO(Long matriculaId, Long moduloId,
        int acertos, int totalQuestoes, int nota, boolean aprovado) {
}
