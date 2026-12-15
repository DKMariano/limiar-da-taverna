package com.uneb.lp3.limiar.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uneb.lp3.limiar.dto.ModuloEntradaDTO;
import com.uneb.lp3.limiar.dto.ModuloSaidaDTO;
import com.uneb.lp3.limiar.dto.mapper.ModuloMapper;
import com.uneb.lp3.limiar.exception.RegistroNaoEncontradoException;
import com.uneb.lp3.limiar.model.Curso;
import com.uneb.lp3.limiar.model.Modulo;
import com.uneb.lp3.limiar.repository.CursoRepository;
import com.uneb.lp3.limiar.repository.ModuloRepository;

import lombok.RequiredArgsConstructor;

/**
 * Regras de Módulo (RF02). Mesmo padrão do CursoService.
 *
 * <p>Um módulo sempre pertence a um curso: o curso vem da URL na criação
 * e não pode ser trocado na edição.</p>
 */
@Service
@RequiredArgsConstructor
public class ModuloService {

    private final ModuloRepository moduloRepository;
    private final CursoRepository cursoRepository;
    private final ModuloMapper moduloMapper;

    /**
     * Lista os módulos de um curso, em ordem. Curso inexistente → 404.
     *
     * @param cursoId id do curso
     * @return módulos do curso (lista vazia se o curso ainda não tiver módulos)
     */
    @Transactional(readOnly = true)
    public List<ModuloSaidaDTO> listarPorCurso(Long cursoId) {
        buscarCurso(cursoId);
        return moduloRepository.findByCursoIdOrderByOrdem(cursoId).stream()
                .map(moduloMapper::paraSaidaDTO)
                .toList();
    }

    /**
     * Busca um módulo pelo id; 404 se não existir.
     *
     * @param id id do módulo
     * @return dados do módulo
     */
    @Transactional(readOnly = true)
    public ModuloSaidaDTO buscarPorId(Long id) {
        return moduloMapper.paraSaidaDTO(buscarModulo(id));
    }

    /**
     * Cria um módulo dentro do curso informado na URL.
     *
     * @param cursoId id do curso (404 se não existir)
     * @param dto     dados editáveis, já validados
     * @return módulo criado, com o id gerado
     */
    @Transactional
    public ModuloSaidaDTO criar(Long cursoId, ModuloEntradaDTO dto) {
        Modulo modulo = new Modulo();
        moduloMapper.copiarCamposEditaveis(dto, modulo);
        modulo.setCurso(buscarCurso(cursoId));
        return moduloMapper.paraSaidaDTO(moduloRepository.save(modulo));
    }

    /**
     * Edita título e ordem de um módulo existente. O curso não muda.
     *
     * @param id  id do módulo
     * @param dto novos valores dos campos editáveis
     * @return módulo atualizado
     */
    @Transactional
    public ModuloSaidaDTO atualizar(Long id, ModuloEntradaDTO dto) {
        Modulo modulo = buscarModulo(id);
        moduloMapper.copiarCamposEditaveis(dto, modulo);
        return moduloMapper.paraSaidaDTO(moduloRepository.save(modulo));
    }

    /**
     * Exclui um módulo. As aulas e questões dele são excluídas junto (cascade na entidade Modulo).
     *
     * @param id id do módulo
     */
    @Transactional
    public void excluir(Long id) {
        moduloRepository.delete(buscarModulo(id));
    }

    /**
     * Busca o módulo pelo id ou lança 404.
     *
     * @param id id do módulo
     * @return entidade encontrada
     */
    private Modulo buscarModulo(Long id) {
        return moduloRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Módulo", id));
    }

    /**
     * Busca o curso pelo id ou lança 404.
     *
     * @param cursoId id do curso
     * @return entidade encontrada
     */
    private Curso buscarCurso(Long cursoId) {
        return cursoRepository.findById(cursoId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Curso", cursoId));
    }
}
