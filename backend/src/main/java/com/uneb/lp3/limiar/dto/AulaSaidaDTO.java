package com.uneb.lp3.limiar.dto;

import com.uneb.lp3.limiar.model.enums.TipoAula;

/**
 * Dados de uma aula que a API devolve (RNF04: a entidade JPA não é exposta).
 *
 * @param id             id da aula
 * @param titulo         título
 * @param ordem          posição no módulo
 * @param tipo           VIDEO ou TEXTO
 * @param conteudo       URL do vídeo ou texto da aula
 * @param duracaoMinutos duração em minutos
 * @param moduloId       id do módulo ao qual a aula pertence
 */
public record AulaSaidaDTO(
        Long id,
        String titulo,
        Integer ordem,
        TipoAula tipo,
        String conteudo,
        Integer duracaoMinutos,
        Long moduloId) {
}
