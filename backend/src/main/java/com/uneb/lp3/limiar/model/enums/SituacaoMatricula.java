package com.uneb.lp3.limiar.model.enums;

/**
 * Situação do aluno em um curso, exibida em "Meus cursos" (RF07).
 *
 * <p>Não é gravada no banco: é calculada no service a cada consulta (RN03).</p>
 */
public enum SituacaoMatricula {

    /** Ainda não cumpriu todas as condições da RN03. */
    EM_ANDAMENTO,

    /** 100% das aulas concluídas e nota mínima (70) em todos os quizzes do curso (RN03). */
    CONCLUIDO
}
