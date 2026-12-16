package com.uneb.lp3.limiar.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Dados que o cliente envia para responder o quiz de um módulo (RF06).
 *
 * <p>Só o módulo e as respostas. Nota, acertos e aprovação são calculados no back-end
 * e não existem aqui (RNF27).</p>
 *
 * <p>Exemplo de JSON:</p>
 * <pre>
 * { "moduloId": 1, "respostas": [ { "questaoId": 1, "alternativa": "B" } ] }
 * </pre>
 *
 * @param moduloId  id do módulo cujo quiz está sendo respondido
 * @param respostas respostas do aluno; cada item também é validado
 */
public record ResultadoQuizEntradaDTO(

        @NotNull(message = "O módulo é obrigatório.")
        @Positive(message = "O id do módulo deve ser positivo.")
        Long moduloId,

        @NotEmpty(message = "Envie ao menos uma resposta.")
        List<@NotNull(message = "A resposta não pode ser nula.") @Valid RespostaQuestaoDTO> respostas) {
}
