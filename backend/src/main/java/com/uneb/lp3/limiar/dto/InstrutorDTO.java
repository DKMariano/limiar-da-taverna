package com.uneb.lp3.limiar.dto;

import com.uneb.lp3.limiar.model.Instrutor;

/**
 * Dados de um instrutor devolvidos pela API (GET /api/instrutores).
 * Usado no campo de seleção de instrutor do formulário de curso.
 *
 * @param id    id do instrutor
 * @param nome  nome do instrutor
 * @param email e-mail do instrutor
 */
public record InstrutorDTO(Long id, String nome, String email) {

    /**
     * Converte a entidade em DTO (DTO só de leitura: não precisa de classe mapper).
     *
     * @param instrutor entidade buscada no banco
     * @return DTO com id, nome e e-mail
     */
    public static InstrutorDTO de(Instrutor instrutor) {
        return new InstrutorDTO(instrutor.getId(), instrutor.getNome(), instrutor.getEmail());
    }
}
