package com.uneb.lp3.limiar.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.uneb.lp3.limiar.model.Curso;
import com.uneb.lp3.limiar.model.enums.CategoriaCurso;
import com.uneb.lp3.limiar.model.enums.StatusCurso;

/**
 * Acesso aos dados de Curso. Só acesso a dados: nenhuma regra de negócio aqui (RNF03).
 *
 * <p>Herda de {@link JpaRepository} os métodos prontos: findById, save, delete, existsById...</p>
 */
public interface CursoRepository extends JpaRepository<Curso, Long> {

    /**
     * Listagem paginada com filtros opcionais, executada no banco (RNF14, barema E2).
     *
     * <p>Filtro com valor {@code null} é ignorado (a condição "IS NULL" fica verdadeira).
     * O título é buscado por "contém", sem diferenciar maiúsculas e minúsculas.</p>
     *
     * <p>Os valores entram como parâmetros ({@code :titulo}), nunca concatenados
     * no texto da consulta: isso evita SQL injection (RNF26, barema F3).</p>
     *
     * <p>O catálogo (RF03) reaproveita este método passando {@code status = PUBLICADO}.</p>
     *
     * @param titulo     trecho do título, ou {@code null} para não filtrar
     * @param categoria  categoria, ou {@code null} para não filtrar
     * @param status     status, ou {@code null} para não filtrar
     * @param instrutorId ID do instrutor, ou {@code null} para não filtrar
     * @param paginacao  página, tamanho e ordenação
     * @return a página de cursos encontrados
     */
    @Query("""
            SELECT c FROM Curso c
            WHERE (:titulo IS NULL OR LOWER(c.titulo) LIKE LOWER(CONCAT('%', :titulo, '%')))
              AND (:categoria IS NULL OR c.categoria = :categoria)
              AND (:status IS NULL OR c.status = :status)
              AND (:instrutorId IS NULL OR c.instrutor.id = :instrutorId)
            """)
    Page<Curso> buscarComFiltros(@Param("titulo") String titulo,
                                 @Param("categoria") CategoriaCurso categoria,
                                 @Param("status") StatusCurso status,
                                 @Param("instrutorId") Long instrutorId,
                                 Pageable paginacao);
}