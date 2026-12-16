package com.uneb.lp3.limiar.dto;

import com.uneb.lp3.limiar.model.enums.Alternativa;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Resposta do aluno a uma questão do quiz (RF06). Vem dentro de {@link ResultadoQuizEntradaDTO}.
 *
 * @param questaoId   id da questão respondida
 * @param alternativa letra escolhida pelo aluno: A, B, C ou D
 */
public record RespostaQuestaoDTO(

        @NotNull(message = "A questão é obrigatória.")
        @Positive(message = "O id da questão deve ser positivo.")
        Long questaoId,

        @NotNull(message = "A alternativa é obrigatória.")
        Alternativa alternativa) {
}
