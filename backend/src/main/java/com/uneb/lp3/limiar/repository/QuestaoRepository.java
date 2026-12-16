package com.uneb.lp3.limiar.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.uneb.lp3.limiar.model.Questao;

/**
 * Acesso aos dados de Questao (RF06). Só acesso a dados: as regras ficam no service.
 *
 * <p>Herda de {@link JpaRepository} os métodos prontos: findById, save, count...</p>
 */
public interface QuestaoRepository extends JpaRepository<Questao, Long> {

    /**
     * Questões do quiz de um módulo, sempre na mesma ordem (filtro feito no banco).
     * O Spring Data monta a consulta a partir do nome: "WHERE modulo.id = ? ORDER BY id".
     *
     * @param moduloId id do módulo
     * @return questões do módulo, da menor para a maior pelo id; lista vazia se não houver quiz
     */
    List<Questao> findByModuloIdOrderById(Long moduloId);

    /**
     * Conta quantos módulos do curso têm pelo menos uma questão, ou seja, quantos quizzes
     * o curso tem. É a base da RN03: o aluno precisa ser aprovado em todos eles.
     * O DISTINCT faz cada módulo contar uma vez, mesmo tendo várias questões.
     *
     * @param cursoId id do curso
     * @return quantidade de módulos do curso que têm quiz
     */
    @Query("SELECT COUNT(DISTINCT q.modulo.id) FROM Questao q WHERE q.modulo.curso.id = :cursoId")
    long contarModulosComQuiz(@Param("cursoId") Long cursoId);
}
