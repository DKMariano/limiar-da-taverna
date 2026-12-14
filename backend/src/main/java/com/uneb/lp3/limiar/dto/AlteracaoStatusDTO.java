package com.uneb.lp3.limiar.dto;

import com.uneb.lp3.limiar.model.enums.StatusCurso;

import jakarta.validation.constraints.NotNull;

/**
 * Corpo do PUT /api/cursos/{id}/status: o único jeito de mudar o status de um curso.
 *
 * <p>Exemplo de JSON: {@code { "status": "PUBLICADO" }}</p>
 *
 * @param status novo status do curso
 */
public record AlteracaoStatusDTO(

        @NotNull(message = "O status é obrigatório.")
        StatusCurso status) {
}
