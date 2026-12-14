package com.uneb.lp3.limiar.dto;

import com.uneb.lp3.limiar.model.enums.CategoriaCurso;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Dados que o cliente envia para criar ou editar um curso (POST e PUT de /api/cursos).
 *
 * <p>Só tem os campos <b>editáveis</b>. Id e status ficam de fora de propósito:
 * são controlados pelo sistema e não podem vir no JSON (RNF27, barema F3).
 * O status muda só pelo endpoint próprio, PUT /api/cursos/{id}/status.</p>
 *
 * <p>As anotações de validação são checadas pelo {@code @Valid} do controller;
 * se algo falhar, a API devolve 400 com a mensagem de cada campo.</p>
 *
 * <p>Exemplo de JSON:</p>
 * <pre>
 * {
 *   "titulo": "Mestrando sua primeira mesa",
 *   "descricao": "Como conduzir uma sessão do início ao fim.",
 *   "cargaHoraria": 8,
 *   "categoria": "MESTRAGEM",
 *   "instrutorId": 1
 * }
 * </pre>
 *
 * @param titulo       título do curso
 * @param descricao    o que o aluno vai aprender
 * @param cargaHoraria carga horária total, em horas
 * @param categoria    um dos valores de {@link CategoriaCurso}
 * @param instrutorId  id de um instrutor existente
 */
public record CursoEntradaDTO(

        @NotBlank(message = "O título é obrigatório.")
        @Size(max = 100, message = "O título deve ter no máximo 100 caracteres.")
        String titulo,

        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres.")
        String descricao,

        @NotNull(message = "A carga horária é obrigatória.")
        @Positive(message = "A carga horária deve ser maior que zero.")
        Integer cargaHoraria,

        @NotNull(message = "A categoria é obrigatória.")
        CategoriaCurso categoria,

        @NotNull(message = "O instrutor é obrigatório.")
        @Positive(message = "O id do instrutor deve ser positivo.")
        Long instrutorId) {
}
