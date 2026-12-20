package com.uneb.lp3.limiar.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uneb.lp3.limiar.model.ResultadoQuiz;

/**
 * Acesso aos dados de ResultadoQuiz (RF06). Só acesso a dados: as regras ficam no service.
 *
 * <p>Existe no máximo um resultado por matrícula e módulo (restrição única na entidade).</p>
 */
public interface ResultadoQuizRepository extends JpaRepository<ResultadoQuiz, Long> {

    /**
     * Resultado já gravado do quiz deste módulo nesta matrícula. Se existir, o service
     * atualiza o mesmo registro: refazer o quiz substitui a nota.
     *
     * @param matriculaId id da matrícula do aluno
     * @param moduloId    id do módulo
     * @return o resultado anterior, ou vazio se o aluno ainda não fez este quiz
     */
    Optional<ResultadoQuiz> findByMatriculaIdAndModuloId(Long matriculaId, Long moduloId);

    /**
     * RN03: quantidade de quizzes da matrícula com nota maior ou igual à informada
     * (o service passa a nota mínima para contar os aprovados).
     *
     * @param matriculaId id da matrícula do aluno
     * @param nota        nota mínima, de 0 a 100
     * @return total de resultados desta matrícula que atingem a nota
     */
    long countByMatriculaIdAndNotaGreaterThanEqual(Long matriculaId, Integer nota);

    /**
     * Apaga todos os resultados de quiz da matrícula. Usado ao cancelar a matrícula, antes de
     * removê-la, porque a chave estrangeira impede apagar a matrícula com registros ligados.
     * Consulta gerada pelo nome: "delete ... where matricula.id = ?".
     *
     * @param matriculaId id da matrícula do aluno
     */
    void deleteByMatriculaId(Long matriculaId);
}
