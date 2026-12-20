package com.uneb.lp3.limiar.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.uneb.lp3.limiar.model.AulaConcluida;

/**
 * Acesso aos dados de AulaConcluida (RF05). Só acesso a dados: as regras ficam no service.
 *
 * <p>Guarda o que o aluno já concluiu em cada matrícula. O progresso (RN02) é calculado
 * a partir daqui: aulas concluídas dividido pelo total de aulas do curso.</p>
 */
public interface AulaConcluidaRepository extends JpaRepository<AulaConcluida, Long> {

    /**
     * RN02: esta aula já foi concluída nesta matrícula? Se sim, o service não grava de novo
     * e o progresso não muda. Consulta gerada pelo nome: "existe aula concluída com
     * matricula.id = ? e aula.id = ?".
     *
     * @param matriculaId id da matrícula do aluno
     * @param aulaId      id da aula
     * @return {@code true} se a aula já estiver concluída nesta matrícula
     */
    boolean existsByMatriculaIdAndAulaId(Long matriculaId, Long aulaId);

    /**
     * RN02: quantidade de aulas concluídas na matrícula (numerador do progresso).
     * O Spring Data monta um "count ... where matricula.id = ?" a partir do nome.
     *
     * @param matriculaId id da matrícula do aluno
     * @return total de aulas concluídas nesta matrícula
     */
    long countByMatriculaId(Long matriculaId);

    /**
     * Ids das aulas concluídas na matrícula, em ordem crescente (RN02). Serve para o
     * service informar quais aulas já foram concluídas sem carregar as entidades.
     *
     * @param matriculaId id da matrícula do aluno
     * @return ids das aulas concluídas, do menor para o maior
     */
    @Query("SELECT ac.aula.id FROM AulaConcluida ac WHERE ac.matricula.id = :matriculaId ORDER BY ac.aula.id")
    List<Long> buscarIdsDasAulas(@Param("matriculaId") Long matriculaId);

    /**
     * Apaga todas as aulas concluídas da matrícula. Usado ao cancelar a matrícula, antes de
     * removê-la, porque a chave estrangeira impede apagar a matrícula com registros ligados.
     * Consulta gerada pelo nome: "delete ... where matricula.id = ?".
     *
     * @param matriculaId id da matrícula do aluno
     */
    void deleteByMatriculaId(Long matriculaId);
}
