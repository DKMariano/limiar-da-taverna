package com.uneb.lp3.limiar.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Dados que o cliente envia para matricular um aluno (POST /api/matriculas).
 *
 * <p>Só os ids do aluno e do curso. A data da matrícula e o id são definidos
 * pelo sistema e não existem aqui (RNF27, barema F3).</p>
 *
 * <p>Exemplo de JSON:</p>
 * <pre>
 * { "alunoId": 2, "cursoId": 2 }
 * </pre>
 *
 * @param alunoId id de um aluno existente
 * @param cursoId id de um curso existente (precisa estar PUBLICADO, RN01)
 */
public record MatriculaEntradaDTO(

        @NotNull(message = "O aluno é obrigatório.")
        @Positive(message = "O id do aluno deve ser positivo.")
        Long alunoId,

        @NotNull(message = "O curso é obrigatório.")
        @Positive(message = "O id do curso deve ser positivo.")
        Long cursoId) {
}
