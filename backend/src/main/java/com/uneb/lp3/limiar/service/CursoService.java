package com.uneb.lp3.limiar.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uneb.lp3.limiar.dto.AlteracaoStatusDTO;
import com.uneb.lp3.limiar.dto.CursoEntradaDTO;
import com.uneb.lp3.limiar.dto.CursoSaidaDTO;
import com.uneb.lp3.limiar.dto.PaginaDTO;
import com.uneb.lp3.limiar.dto.mapper.CursoMapper;
import com.uneb.lp3.limiar.exception.RegistroNaoEncontradoException;
import com.uneb.lp3.limiar.exception.RegraNegocioException;
import com.uneb.lp3.limiar.model.Curso;
import com.uneb.lp3.limiar.model.Instrutor;
import com.uneb.lp3.limiar.model.enums.CategoriaCurso;
import com.uneb.lp3.limiar.model.enums.StatusCurso;
import com.uneb.lp3.limiar.repository.CursoRepository;
import com.uneb.lp3.limiar.repository.InstrutorRepository;
import com.uneb.lp3.limiar.repository.MatriculaRepository;

import lombok.RequiredArgsConstructor;

/**
 * Regras de negócio de Curso (RF01 e RN04). Toda a lógica fica aqui, não no controller (RNF03).
 *
 * <p>{@code @Transactional}: cada método roda numa transação. Se der erro no meio,
 * nada é gravado. Também permite ler o instrutor (carregado como LAZY) ao montar o DTO.</p>
 *
 * <p>{@code @RequiredArgsConstructor} (Lombok): gera o construtor com os campos {@code final};
 * o Spring usa esse construtor para injetar os repositories e o mapper.</p>
 */
@Service
@RequiredArgsConstructor
public class CursoService {

    private final CursoRepository cursoRepository;
    private final InstrutorRepository instrutorRepository;
    private final MatriculaRepository matriculaRepository;
    private final CursoMapper cursoMapper;

    /**
     * Lista cursos com paginação e filtros opcionais, ordenados por título (RF01, RNF14).
     * Texto de título vazio é tratado como "sem filtro".
     */
    @Transactional(readOnly = true)
    public PaginaDTO<CursoSaidaDTO> listar(String titulo, CategoriaCurso categoria, StatusCurso status,
                                           int pagina, int tamanho) {
        String tituloFiltro = (titulo == null || titulo.isBlank()) ? null : titulo.trim();
        PageRequest paginacao = PageRequest.of(pagina, tamanho, Sort.by("titulo"));

        return PaginaDTO.de(
                cursoRepository.buscarComFiltros(tituloFiltro, categoria, status, paginacao)
                        .map(cursoMapper::paraSaidaDTO));
    }

    /** Busca um curso pelo id; 404 se não existir. */
    @Transactional(readOnly = true)
    public CursoSaidaDTO buscarPorId(Long id) {
        return cursoMapper.paraSaidaDTO(buscarCurso(id));
    }

    /** Cria um curso. Todo curso novo nasce como RASCUNHO (valor padrão da entidade). */
    @Transactional
    public CursoSaidaDTO criar(CursoEntradaDTO dto) {
        Curso curso = new Curso();
        cursoMapper.copiarCamposEditaveis(dto, curso, buscarInstrutor(dto.instrutorId()));
        return cursoMapper.paraSaidaDTO(cursoRepository.save(curso));
    }

    /**
     * Edita um curso existente: busca o registro e altera só os campos editáveis (RNF27).
     * Id e status não mudam aqui.
     */
    @Transactional
    public CursoSaidaDTO atualizar(Long id, CursoEntradaDTO dto) {
        Curso curso = buscarCurso(id);
        cursoMapper.copiarCamposEditaveis(dto, curso, buscarInstrutor(dto.instrutorId()));
        return cursoMapper.paraSaidaDTO(cursoRepository.save(curso));
    }

    /** Muda o status do curso (publicar, arquivar ou voltar a rascunho). */
    @Transactional
    public CursoSaidaDTO alterarStatus(Long id, AlteracaoStatusDTO dto) {
        Curso curso = buscarCurso(id);
        curso.setStatus(dto.status());
        return cursoMapper.paraSaidaDTO(cursoRepository.save(curso));
    }

    /**
     * Exclui um curso.
     *
     * <p>RN04: curso com matrículas não pode ser excluído, apenas arquivado.
     * Sem matrículas, a exclusão apaga em cascata os módulos, aulas e questões do curso.</p>
     */
    @Transactional
    public void excluir(Long id) {
        Curso curso = buscarCurso(id);
        if (matriculaRepository.existsByCursoId(id)) {
            throw new RegraNegocioException(
                    "Curso com matrículas não pode ser excluído. Altere o status para ARQUIVADO.");
        }
        cursoRepository.delete(curso);
    }

    /** Busca a entidade pelo id ou lança 404. Usado por todos os métodos acima. */
    private Curso buscarCurso(Long id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Curso", id));
    }

    /** O instrutor informado precisa existir; senão, 404. */
    private Instrutor buscarInstrutor(Long instrutorId) {
        return instrutorRepository.findById(instrutorId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Instrutor", instrutorId));
    }
}
