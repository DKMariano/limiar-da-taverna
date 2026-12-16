package com.uneb.lp3.limiar.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uneb.lp3.limiar.model.Aula;

/**
 * Acesso aos dados de Aula (RF02). Só acesso a dados: as regras ficam no AulaService.
 *
 * <p>As consultas são montadas pelo Spring Data a partir do nome do método.</p>
 */
public interface AulaRepository extends JpaRepository<Aula, Long> {

    /**
     * Aulas de um módulo, já ordenadas pela ordem (filtro feito no banco, barema E2).
     *
     * @param moduloId id do módulo
     * @return aulas do módulo, da primeira à última
     */
    List<Aula> findByModuloIdOrderByOrdem(Long moduloId);

    /**
     * RN04 na criação: já existe aula com esta ordem no módulo?
     *
     * @param moduloId id do módulo
     * @param ordem    ordem informada para a aula nova
     * @return {@code true} se a ordem já estiver ocupada
     */
    boolean existsByModuloIdAndOrdem(Long moduloId, Integer ordem);

    /**
     * RN04 na edição: já existe OUTRA aula (id diferente) com esta ordem no módulo?
     * Sem o "IdNot", a própria aula editada seria contada e a edição sempre daria 409.
     *
     * @param moduloId id do módulo
     * @param ordem    nova ordem informada
     * @param id       id da aula que está sendo editada
     * @return {@code true} se outra aula do módulo já usar esta ordem
     */
    boolean existsByModuloIdAndOrdemAndIdNot(Long moduloId, Integer ordem, Long id);

    /**
     * RN02: total de aulas do curso (denominador do progresso). Soma as aulas de todos os
     * módulos do curso. O Spring Data lê "ModuloCurso" como aula.modulo.curso e monta um
     * "count ... where modulo.curso.id = ?" no banco.
     *
     * @param cursoId id do curso
     * @return quantidade de aulas do curso (0 se o curso não tiver aulas)
     */
    long countByModuloCursoId(Long cursoId);
}
