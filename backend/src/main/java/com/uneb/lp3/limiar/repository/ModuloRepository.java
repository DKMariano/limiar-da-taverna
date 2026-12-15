package com.uneb.lp3.limiar.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uneb.lp3.limiar.model.Modulo;

/**
 * Acesso aos dados de Módulo (RF02). Só acesso a dados: as regras ficam no ModuloService.
 *
 * <p>Herda de {@link JpaRepository} os métodos prontos: findById, save, delete, existsById...</p>
 */
public interface ModuloRepository extends JpaRepository<Modulo, Long> {

    /**
     * Módulos de um curso, já ordenados pela ordem (filtro feito no banco, barema E2).
     * O Spring Data monta a consulta a partir do nome: "WHERE curso.id = ? ORDER BY ordem".
     *
     * @param cursoId id do curso
     * @return módulos do curso, do primeiro ao último
     */
    List<Modulo> findByCursoIdOrderByOrdem(Long cursoId);
}
