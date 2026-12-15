package com.uneb.lp3.limiar.dto.mapper;

import org.springframework.stereotype.Component;

import com.uneb.lp3.limiar.dto.ModuloEntradaDTO;
import com.uneb.lp3.limiar.dto.ModuloSaidaDTO;
import com.uneb.lp3.limiar.model.Modulo;

/**
 * Converte entre a entidade {@link Modulo} e os DTOs de módulo (mesmo padrão do CursoMapper).
 */
@Component
public class ModuloMapper {

    /**
     * Entidade → DTO de saída.
     *
     * @param modulo entidade buscada ou salva no banco
     * @return DTO com os dados do módulo e o id do curso
     */
    public ModuloSaidaDTO paraSaidaDTO(Modulo modulo) {
        return new ModuloSaidaDTO(
                modulo.getId(),
                modulo.getTitulo(),
                modulo.getOrdem(),
                modulo.getCurso().getId());
    }

    /**
     * Copia para o módulo SOMENTE os campos editáveis do DTO (RNF27).
     * O curso não é copiado: na criação o service o define; na edição ele não muda.
     *
     * @param dto    dados recebidos do cliente, já validados
     * @param modulo módulo que vai receber os dados (novo ou encontrado no banco)
     */
    public void copiarCamposEditaveis(ModuloEntradaDTO dto, Modulo modulo) {
        modulo.setTitulo(dto.titulo());
        modulo.setOrdem(dto.ordem());
    }
}
