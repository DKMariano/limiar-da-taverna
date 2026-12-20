package com.uneb.lp3.limiar.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uneb.lp3.limiar.dto.MatriculaEntradaDTO;
import com.uneb.lp3.limiar.dto.MatriculaSaidaDTO;
import com.uneb.lp3.limiar.dto.mapper.MatriculaMapper;
import com.uneb.lp3.limiar.exception.RegistroNaoEncontradoException;
import com.uneb.lp3.limiar.exception.RegraNegocioException;
import com.uneb.lp3.limiar.model.Aluno;
import com.uneb.lp3.limiar.model.Curso;
import com.uneb.lp3.limiar.model.Matricula;
import com.uneb.lp3.limiar.model.enums.StatusCurso;
import com.uneb.lp3.limiar.repository.AlunoRepository;
import com.uneb.lp3.limiar.repository.AulaConcluidaRepository;
import com.uneb.lp3.limiar.repository.CursoRepository;
import com.uneb.lp3.limiar.repository.MatriculaRepository;
import com.uneb.lp3.limiar.repository.ResultadoQuizRepository;

import lombok.RequiredArgsConstructor;

/**
 * Regras da matrícula (RF04 e RN01).
 *
 * <p>RN01, verificada aqui no back-end antes de salvar:</p>
 * <ul>
 *   <li>só é possível matricular-se em curso PUBLICADO → senão 409;</li>
 *   <li>cada aluno tem no máximo uma matrícula por curso → senão 409.
 *       O banco também impede (unique aluno_id + curso_id), mas verificamos antes
 *       para devolver uma mensagem clara.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final AlunoRepository alunoRepository;
    private final CursoRepository cursoRepository;
    private final MatriculaMapper matriculaMapper;
    private final AulaConcluidaRepository aulaConcluidaRepository;
    private final ResultadoQuizRepository resultadoQuizRepository;

    /**
     * Matricula o aluno no curso.
     *
     * <p>Ordem das verificações: aluno e curso existem (404) → curso PUBLICADO (409)
     * → aluno ainda não matriculado nesse curso (409). A data é a de hoje,
     * definida pelo sistema (RNF27).</p>
     *
     * @param dto ids do aluno e do curso, já validados
     * @return matrícula criada, com o id gerado
     */
    @Transactional
    public MatriculaSaidaDTO criar(MatriculaEntradaDTO dto) {
        Aluno aluno = buscarAluno(dto.alunoId());
        Curso curso = buscarCurso(dto.cursoId());

        if (curso.getStatus() != StatusCurso.PUBLICADO) {
            throw new RegraNegocioException(
                    "Só é possível matricular-se em curso PUBLICADO. Este curso está " + curso.getStatus() + ".");
        }
        if (matriculaRepository.existsByAlunoIdAndCursoId(aluno.getId(), curso.getId())) {
            throw new RegraNegocioException("O aluno já está matriculado neste curso.");
        }

        Matricula matricula = new Matricula();
        matricula.setAluno(aluno);
        matricula.setCurso(curso);
        matricula.setDataMatricula(LocalDate.now());
        return matriculaMapper.paraSaidaDTO(matriculaRepository.save(matricula));
    }

    /**
     * Cancela a matrícula do aluno (o aluno se retira do curso).
     *
     * <p>Apaga primeiro as aulas concluídas e os resultados de quiz da matrícula, que apontam
     * para ela, e só então a própria matrícula. Tudo na mesma transação: se algo falhar,
     * nada é apagado. Depois disso o aluno pode se matricular de novo no curso (RN01),
     * começando do zero.</p>
     *
     * @param matriculaId id da matrícula a cancelar
     * @throws RegistroNaoEncontradoException se a matrícula não existir (404)
     */
    @Transactional
    public void cancelar(Long matriculaId) {
        Matricula matricula = matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Matrícula", matriculaId));

        aulaConcluidaRepository.deleteByMatriculaId(matriculaId);
        resultadoQuizRepository.deleteByMatriculaId(matriculaId);
        matriculaRepository.delete(matricula);
    }

    /**
     * Busca o aluno pelo id ou lança 404.
     *
     * @param alunoId id do aluno informado no DTO
     * @return entidade encontrada
     */
    private Aluno buscarAluno(Long alunoId) {
        return alunoRepository.findById(alunoId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Aluno", alunoId));
    }

    /**
     * Busca o curso pelo id ou lança 404.
     *
     * @param cursoId id do curso informado no DTO
     * @return entidade encontrada
     */
    private Curso buscarCurso(Long cursoId) {
        return cursoRepository.findById(cursoId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Curso", cursoId));
    }
}
