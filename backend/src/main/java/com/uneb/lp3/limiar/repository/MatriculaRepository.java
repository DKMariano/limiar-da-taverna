package com.uneb.lp3.limiar.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uneb.lp3.limiar.model.Matricula;

/**
 * Acesso aos dados de Matrícula.
 *
 * <p>Criado na Parte 1.6 porque o CursoService precisa dele para a RN04.
 * O Integrante 4 acrescenta aqui os métodos da matrícula (RF04, RN01).</p>
 */
public interface MatriculaRepository extends JpaRepository<Matricula, Long> {

    /**
     * Verifica se o curso tem alguma matrícula (RN04: curso com matrículas não pode ser excluído).
     * O Spring Data monta a consulta a partir do nome do método: "existe matrícula com curso.id = ?".
     *
     * @param cursoId id do curso
     * @return {@code true} se houver pelo menos uma matrícula no curso
     */
    boolean existsByCursoId(Long cursoId);

    /**
     * RN01 (Integrante 4): o aluno já tem matrícula neste curso?
     * Consulta gerada pelo nome: "existe matrícula com aluno.id = ? e curso.id = ?".
     *
     * @param alunoId id do aluno
     * @param cursoId id do curso
     * @return {@code true} se o aluno já estiver matriculado no curso
     */
    boolean existsByAlunoIdAndCursoId(Long alunoId, Long cursoId);

    /**
     * Matrículas do aluno, da mais recente para a mais antiga. É a base de "Meus cursos" (RF07).
     * Consulta gerada pelo nome: "WHERE aluno.id = ? ORDER BY dataMatricula DESC".
     *
     * @param alunoId id do aluno
     * @return matrículas do aluno, da data mais recente para a mais antiga; lista vazia se não houver
     */
    List<Matricula> findByAlunoIdOrderByDataMatriculaDesc(Long alunoId);
}
