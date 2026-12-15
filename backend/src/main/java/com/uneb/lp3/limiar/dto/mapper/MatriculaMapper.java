package com.uneb.lp3.limiar.dto.mapper;

import org.springframework.stereotype.Component;

import com.uneb.lp3.limiar.dto.MatriculaSaidaDTO;
import com.uneb.lp3.limiar.model.Matricula;

/**
 * Converte a entidade {@link Matricula} no DTO de saída.
 *
 * <p>Não há {@code copiarCamposEditaveis}: a matrícula não tem campo de texto editável.
 * O service busca o aluno e o curso pelos ids e preenche a data.</p>
 */
@Component
public class MatriculaMapper {

    /**
     * Entidade → DTO de saída.
     *
     * @param matricula entidade salva no banco
     * @return DTO com ids, nome do aluno, título do curso e data
     */
    public MatriculaSaidaDTO paraSaidaDTO(Matricula matricula) {
        return new MatriculaSaidaDTO(
                matricula.getId(),
                matricula.getAluno().getId(),
                matricula.getAluno().getNome(),
                matricula.getCurso().getId(),
                matricula.getCurso().getTitulo(),
                matricula.getDataMatricula());
    }
}
