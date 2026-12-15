package com.uneb.lp3.limiar.dto;

import com.uneb.lp3.limiar.model.enums.TipoAula;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Dados que o cliente envia para criar ou editar uma aula
 * (POST /api/modulos/{moduloId}/aulas e PUT /api/aulas/{id}).
 *
 * <p>Só campos editáveis. O id é gerado pelo banco e o módulo vem da URL (RNF27).
 * A ordem única no módulo (RN04) não é validada aqui, e sim no AulaService,
 * porque depende do banco.</p>
 *
 * <p>Exemplo de JSON:</p>
 * <pre>
 * {
 *   "titulo": "Rolando os dados",
 *   "ordem": 3,
 *   "tipo": "VIDEO",
 *   "conteudo": "https://www.youtube.com/watch?v=exemplo",
 *   "duracaoMinutos": 12
 * }
 * </pre>
 *
 * @param titulo         título da aula
 * @param ordem          posição da aula no módulo (única no módulo, RN04)
 * @param tipo           VIDEO ou TEXTO
 * @param conteudo       URL do vídeo (VIDEO) ou o texto da aula (TEXTO)
 * @param duracaoMinutos duração em minutos
 */
public record AulaEntradaDTO(

        @NotBlank(message = "O título é obrigatório.")
        @Size(max = 100, message = "O título deve ter no máximo 100 caracteres.")
        String titulo,

        @NotNull(message = "A ordem é obrigatória.")
        @Positive(message = "A ordem deve ser maior que zero.")
        Integer ordem,

        @NotNull(message = "O tipo é obrigatório (VIDEO ou TEXTO).")
        TipoAula tipo,

        @NotBlank(message = "O conteúdo é obrigatório (URL do vídeo ou texto da aula).")
        @Size(max = 2000, message = "O conteúdo deve ter no máximo 2000 caracteres.")
        String conteudo,

        @NotNull(message = "A duração é obrigatória.")
        @Positive(message = "A duração deve ser maior que zero.")
        Integer duracaoMinutos) {
}
