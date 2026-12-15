package com.uneb.lp3.limiar.dto.mapper;

import org.springframework.stereotype.Component;

import com.uneb.lp3.limiar.dto.AulaEntradaDTO;
import com.uneb.lp3.limiar.dto.AulaSaidaDTO;
import com.uneb.lp3.limiar.model.Aula;

/**
 * Converte entre a entidade {@link Aula} e os DTOs de aula (mesmo padrão do CursoMapper).
 */
@Component
public class AulaMapper {

    /**
     * Entidade → DTO de saída.
     *
     * @param aula entidade buscada ou salva no banco
     * @return DTO com os dados da aula e o id do módulo
     */
    public AulaSaidaDTO paraSaidaDTO(Aula aula) {
        return new AulaSaidaDTO(
                aula.getId(),
                aula.getTitulo(),
                aula.getOrdem(),
                aula.getTipo(),
                aula.getConteudo(),
                aula.getDuracaoMinutos(),
                aula.getModulo().getId());
    }

    /**
     * Copia para a aula SOMENTE os campos editáveis do DTO (RNF27).
     * O módulo não é copiado: na criação o service o define; na edição ele não muda.
     *
     * @param dto  dados recebidos do cliente, já validados
     * @param aula aula que vai receber os dados (nova ou encontrada no banco)
     */
    public void copiarCamposEditaveis(AulaEntradaDTO dto, Aula aula) {
        aula.setTitulo(dto.titulo());
        aula.setOrdem(dto.ordem());
        aula.setTipo(dto.tipo());
        aula.setConteudo(dto.conteudo());
        aula.setDuracaoMinutos(dto.duracaoMinutos());
    }
}
