package com.uneb.lp3.limiar.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Dados que o cliente envia para marcar uma aula como concluída
 * (POST /api/matriculas/{matriculaId}/aulas-concluidas).
 *
 * <p>Só o id da aula. A matrícula vem da URL; o id do registro e a data de conclusão
 * são definidos pelo sistema e não existem aqui (RNF27, barema F3).</p>
 *
 * <p>Exemplo de JSON:</p>
 * <pre>
 * { "aulaId": 2 }
 * </pre>
 *
 * @param aulaId id de uma aula existente, que precise pertencer ao curso da matrícula
 */
public record AulaConcluidaEntradaDTO(

        @NotNull(message = "A aula é obrigatória.")
        @Positive(message = "O id da aula deve ser positivo.")
        Long aulaId) {
}
