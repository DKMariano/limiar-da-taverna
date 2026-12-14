package com.uneb.lp3.limiar.dto;

import com.uneb.lp3.limiar.model.enums.CategoriaCurso;
import com.uneb.lp3.limiar.model.enums.StatusCurso;

/**
 * Dados de um curso que a API devolve ao cliente (RNF04: a API não expõe a entidade JPA).
 *
 * <p>Leva o id e o nome do instrutor, em vez do objeto Instrutor inteiro,
 * para a tela mostrar o nome sem outra requisição.</p>
 *
 * @param id            id do curso
 * @param titulo        título
 * @param descricao     descrição
 * @param cargaHoraria  carga horária, em horas
 * @param categoria     categoria
 * @param status        RASCUNHO, PUBLICADO ou ARQUIVADO
 * @param instrutorId   id do instrutor
 * @param instrutorNome nome do instrutor
 */
public record CursoSaidaDTO(
        Long id,
        String titulo,
        String descricao,
        Integer cargaHoraria,
        CategoriaCurso categoria,
        StatusCurso status,
        Long instrutorId,
        String instrutorNome) {
}
