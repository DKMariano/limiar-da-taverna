package com.uneb.lp3.limiar.dto;

/**
 * Progresso do aluno em uma matrícula, devolvido pela API (RF05, RN02; RNF04: a entidade
 * JPA não é exposta).
 *
 * <p>É um valor calculado a cada consulta: não existe coluna de progresso no banco e,
 * por isso, o cliente nunca o envia no JSON.</p>
 *
 * @param matriculaId     id da matrícula a que o progresso se refere
 * @param aulasConcluidas quantidade de aulas já concluídas nesta matrícula
 * @param totalAulas      total de aulas do curso (soma das aulas de todos os módulos)
 * @param progresso       percentual de 0 a 100, arredondado para baixo; 0 se o curso não tiver aulas
 */
public record ProgressoDTO(Long matriculaId, long aulasConcluidas, long totalAulas, int progresso) {
}
