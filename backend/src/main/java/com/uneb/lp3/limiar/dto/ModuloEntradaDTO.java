package com.uneb.lp3.limiar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Dados que o cliente envia para criar ou editar um módulo
 * (POST /api/cursos/{cursoId}/modulos e PUT /api/modulos/{id}).
 *
 * <p>Só campos editáveis. O id é gerado pelo banco e o curso vem da URL,
 * por isso nenhum dos dois está aqui (RNF27, barema F3).</p>
 *
 * <p>Exemplo de JSON:</p>
 * <pre>
 * { "titulo": "Preparando a sessão", "ordem": 3 }
 * </pre>
 *
 * @param titulo título do módulo
 * @param ordem  posição do módulo dentro do curso (1, 2, 3...)
 */
public record ModuloEntradaDTO(

        @NotBlank(message = "O título é obrigatório.")
        @Size(max = 100, message = "O título deve ter no máximo 100 caracteres.")
        String titulo,

        @NotNull(message = "A ordem é obrigatória.")
        @Positive(message = "A ordem deve ser maior que zero.")
        Integer ordem) {
}
