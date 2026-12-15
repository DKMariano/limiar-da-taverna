package com.uneb.lp3.limiar.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uneb.lp3.limiar.dto.AulaEntradaDTO;
import com.uneb.lp3.limiar.dto.AulaSaidaDTO;
import com.uneb.lp3.limiar.dto.mapper.AulaMapper;
import com.uneb.lp3.limiar.exception.RegistroNaoEncontradoException;
import com.uneb.lp3.limiar.exception.RegraNegocioException;
import com.uneb.lp3.limiar.model.Aula;
import com.uneb.lp3.limiar.model.Modulo;
import com.uneb.lp3.limiar.repository.AulaRepository;
import com.uneb.lp3.limiar.repository.ModuloRepository;

import lombok.RequiredArgsConstructor;

/**
 * Regras de Aula (RF02 e RN04, segunda parte). Mesmo padrão do CursoService.
 *
 * <p>RN04: a ordem da aula é única dentro do módulo. O banco também impede
 * a repetição (unique em modulo_id + ordem), mas verificamos antes no service
 * para responder 409 com uma mensagem clara, na criação e na edição.</p>
 */
@Service
@RequiredArgsConstructor
public class AulaService {

    private final AulaRepository aulaRepository;
    private final ModuloRepository moduloRepository;
    private final AulaMapper aulaMapper;

    /**
     * Lista as aulas de um módulo, em ordem. Módulo inexistente → 404.
     *
     * @param moduloId id do módulo
     * @return aulas do módulo (lista vazia se ainda não houver aulas)
     */
    @Transactional(readOnly = true)
    public List<AulaSaidaDTO> listarPorModulo(Long moduloId) {
        buscarModulo(moduloId);
        return aulaRepository.findByModuloIdOrderByOrdem(moduloId).stream()
                .map(aulaMapper::paraSaidaDTO)
                .toList();
    }

    /**
     * Busca uma aula pelo id; 404 se não existir.
     *
     * @param id id da aula
     * @return dados da aula
     */
    @Transactional(readOnly = true)
    public AulaSaidaDTO buscarPorId(Long id) {
        return aulaMapper.paraSaidaDTO(buscarAula(id));
    }

    /**
     * Cria uma aula no módulo informado na URL.
     * RN04: se a ordem já estiver ocupada no módulo → 409.
     *
     * @param moduloId id do módulo (404 se não existir)
     * @param dto      dados editáveis, já validados
     * @return aula criada, com o id gerado
     */
    @Transactional
    public AulaSaidaDTO criar(Long moduloId, AulaEntradaDTO dto) {
        Modulo modulo = buscarModulo(moduloId);
        if (aulaRepository.existsByModuloIdAndOrdem(moduloId, dto.ordem())) {
            throw new RegraNegocioException(mensagemOrdemRepetida(dto.ordem()));
        }
        Aula aula = new Aula();
        aulaMapper.copiarCamposEditaveis(dto, aula);
        aula.setModulo(modulo);
        return aulaMapper.paraSaidaDTO(aulaRepository.save(aula));
    }

    /**
     * Edita uma aula existente. O módulo não muda.
     * RN04: se OUTRA aula do mesmo módulo já usar a nova ordem → 409.
     * Manter a ordem que a aula já tinha é permitido.
     *
     * @param id  id da aula
     * @param dto novos valores dos campos editáveis
     * @return aula atualizada
     */
    @Transactional
    public AulaSaidaDTO atualizar(Long id, AulaEntradaDTO dto) {
        Aula aula = buscarAula(id);
        Long moduloId = aula.getModulo().getId();
        if (aulaRepository.existsByModuloIdAndOrdemAndIdNot(moduloId, dto.ordem(), id)) {
            throw new RegraNegocioException(mensagemOrdemRepetida(dto.ordem()));
        }
        aulaMapper.copiarCamposEditaveis(dto, aula);
        return aulaMapper.paraSaidaDTO(aulaRepository.save(aula));
    }

    /**
     * Exclui uma aula.
     *
     * @param id id da aula
     */
    @Transactional
    public void excluir(Long id) {
        aulaRepository.delete(buscarAula(id));
    }

    /**
     * Mensagem da RN04, igual na criação e na edição.
     *
     * @param ordem ordem que o cliente tentou usar
     * @return texto devolvido no 409
     */
    private String mensagemOrdemRepetida(Integer ordem) {
        return "Já existe uma aula com a ordem " + ordem + " neste módulo. A ordem das aulas deve ser única no módulo.";
    }

    /**
     * Busca a aula pelo id ou lança 404.
     *
     * @param id id da aula
     * @return entidade encontrada
     */
    private Aula buscarAula(Long id) {
        return aulaRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Aula", id));
    }

    /**
     * Busca o módulo pelo id ou lança 404.
     *
     * @param moduloId id do módulo
     * @return entidade encontrada
     */
    private Modulo buscarModulo(Long moduloId) {
        return moduloRepository.findById(moduloId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Módulo", moduloId));
    }
}
