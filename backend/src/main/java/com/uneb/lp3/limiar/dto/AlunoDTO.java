package com.uneb.lp3.limiar.dto;

import com.uneb.lp3.limiar.model.Aluno;

/**
 * Dados de um aluno devolvidos pela API (GET /api/alunos).
 * Usado no seletor de "aluno atual" da barra superior do front-end (o sistema não tem login).
 *
 * @param id    id do aluno
 * @param nome  nome do aluno
 * @param email e-mail do aluno
 */
public record AlunoDTO(Long id, String nome, String email) {

    /**
     * Converte a entidade em DTO (DTO só de leitura: não precisa de classe mapper).
     *
     * @param aluno entidade buscada no banco
     * @return DTO com id, nome e e-mail
     */
    public static AlunoDTO de(Aluno aluno) {
        return new AlunoDTO(aluno.getId(), aluno.getNome(), aluno.getEmail());
    }
}
