package com.uneb.lp3.limiar.dto;

import java.time.LocalDate;

/**
 * Dados de uma matrícula que a API devolve (RNF04: a entidade JPA não é exposta).
 *
 * <p>Leva o nome do aluno e o título do curso para a tela mostrar sem outra requisição.</p>
 *
 * @param id            id da matrícula
 * @param alunoId       id do aluno
 * @param alunoNome     nome do aluno
 * @param cursoId       id do curso
 * @param cursoTitulo   título do curso
 * @param dataMatricula data em que a matrícula foi feita (preenchida pelo sistema)
 */
public record MatriculaSaidaDTO(
        Long id,
        Long alunoId,
        String alunoNome,
        Long cursoId,
        String cursoTitulo,
        LocalDate dataMatricula) {
}
