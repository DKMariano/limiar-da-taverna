package com.uneb.lp3.limiar.dto;

import java.time.LocalDate;

import com.uneb.lp3.limiar.model.enums.SituacaoMatricula;

/**
 * Um curso da tela "Meus cursos" do aluno (RF07; RNF04: a entidade JPA não é exposta).
 *
 * <p>{@code progresso} e {@code situacao} são valores calculados pelo service a cada consulta
 * (RN02 e RN03): não existem colunas para eles no banco e o cliente nunca os envia.</p>
 *
 * @param matriculaId   id da matrícula do aluno no curso
 * @param cursoId       id do curso
 * @param cursoTitulo   título do curso
 * @param dataMatricula data em que a matrícula foi feita
 * @param progresso     percentual de 0 a 100 das aulas concluídas, calculado (RN02)
 * @param situacao      EM_ANDAMENTO ou CONCLUIDO, calculada (RN03)
 */
public record MeuCursoDTO(Long matriculaId, Long cursoId, String cursoTitulo,
        LocalDate dataMatricula, int progresso, SituacaoMatricula situacao) {
}
