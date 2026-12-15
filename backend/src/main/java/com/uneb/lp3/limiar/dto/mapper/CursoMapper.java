package com.uneb.lp3.limiar.dto.mapper;

import org.springframework.stereotype.Component;

import com.uneb.lp3.limiar.dto.CursoEntradaDTO;
import com.uneb.lp3.limiar.dto.CursoSaidaDTO;
import com.uneb.lp3.limiar.model.Curso;
import com.uneb.lp3.limiar.model.Instrutor;

/**
 * Converte entre a entidade {@link Curso} e os DTOs de curso.
 *
 * <p>{@code @Component}: o Spring cria um único objeto desta classe e o entrega
 * a quem pedir (injeção de dependência), como o CursoService.</p>
 */
@Component
public class CursoMapper {

    /**
     * Entidade → DTO de saída (o que vai no JSON de resposta).
     *
     * @param curso entidade buscada ou salva no banco
     * @return DTO com os dados do curso e o nome do instrutor
     */
    public CursoSaidaDTO paraSaidaDTO(Curso curso) {
        return new CursoSaidaDTO(
                curso.getId(),
                curso.getTitulo(),
                curso.getDescricao(),
                curso.getCargaHoraria(),
                curso.getCategoria(),
                curso.getStatus(),
                curso.getInstrutor().getId(),
                curso.getInstrutor().getNome());
    }

    /**
     * Copia para o curso SOMENTE os campos editáveis do DTO (RNF27).
     *
     * <p>Usado tanto na criação (curso novo) quanto na edição (curso encontrado no banco).
     * Id e status nunca são copiados: na edição, o registro existente é alterado,
     * e não substituído por outro (barema F2).</p>
     *
     * @param dto       dados recebidos do cliente, já validados
     * @param curso     curso que vai receber os dados
     * @param instrutor instrutor já buscado no banco pelo service
     */
    public void copiarCamposEditaveis(CursoEntradaDTO dto, Curso curso, Instrutor instrutor) {
        curso.setTitulo(dto.titulo());
        curso.setDescricao(dto.descricao());
        curso.setCargaHoraria(dto.cargaHoraria());
        curso.setCategoria(dto.categoria());
        curso.setInstrutor(instrutor);
    }
}
