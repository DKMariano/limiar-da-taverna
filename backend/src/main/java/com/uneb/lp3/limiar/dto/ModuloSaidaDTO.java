package com.uneb.lp3.limiar.dto;

/**
 * Dados de um módulo que a API devolve (RNF04: a entidade JPA não é exposta).
 *
 * <p>As aulas não vêm aqui: o front pede as aulas de cada módulo em
 * GET /api/modulos/{id}/aulas.</p>
 *
 * @param id      id do módulo
 * @param titulo  título
 * @param ordem   posição no curso
 * @param cursoId id do curso ao qual o módulo pertence
 */
public record ModuloSaidaDTO(
        Long id,
        String titulo,
        Integer ordem,
        Long cursoId) {
}
