package com.uneb.lp3.limiar.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uneb.lp3.limiar.dto.MeuCursoDTO;
import com.uneb.lp3.limiar.exception.RegistroNaoEncontradoException;
import com.uneb.lp3.limiar.model.Matricula;
import com.uneb.lp3.limiar.model.enums.SituacaoMatricula;
import com.uneb.lp3.limiar.repository.AlunoRepository;
import com.uneb.lp3.limiar.repository.MatriculaRepository;
import com.uneb.lp3.limiar.repository.QuestaoRepository;
import com.uneb.lp3.limiar.repository.ResultadoQuizRepository;

import lombok.RequiredArgsConstructor;

/**
 * Regras da tela "Meus cursos" do aluno (RF07 e RN03).
 *
 * <p>RN03: a situação da matrícula é CONCLUIDO somente quando as duas condições são verdadeiras
 * ao mesmo tempo: (1) o progresso é 100% (todas as aulas do curso concluídas) e (2) o aluno
 * tem nota mínima ({@link QuizService#NOTA_MINIMA}) em todos os quizzes do curso. Se qualquer
 * uma falhar, a situação é EM_ANDAMENTO. Um curso sem nenhum quiz exige apenas os 100% das aulas.</p>
 *
 * <p>Progresso e situação nunca são gravados: são calculados a cada chamada. O progresso vem do
 * {@link ProgressoService}, para o cálculo ficar em um lugar só.</p>
 *
 * <p>Os DTOs são montados dentro do método {@code @Transactional}: com
 * {@code open-in-view=false} e o curso da matrícula em LAZY, só dentro da transação a sessão
 * continua aberta para ler o título do curso.</p>
 */
@Service
@RequiredArgsConstructor
public class MeusCursosService {

    private final AlunoRepository alunoRepository;
    private final MatriculaRepository matriculaRepository;
    private final ProgressoService progressoService;
    private final QuestaoRepository questaoRepository;
    private final ResultadoQuizRepository resultadoQuizRepository;

    /**
     * Lista os cursos do aluno, da matrícula mais recente para a mais antiga, com progresso e
     * situação calculados (RF07).
     *
     * <p>Aluno existente sem matrículas não é erro: o resultado é uma lista vazia.</p>
     *
     * @param alunoId id do aluno, vindo da URL
     * @return cursos do aluno com progresso (0 a 100) e situação; lista vazia se não houver matrículas
     * @throws RegistroNaoEncontradoException se o aluno não existir (404)
     */
    @Transactional(readOnly = true)
    public List<MeuCursoDTO> listar(Long alunoId) {
        if (!alunoRepository.existsById(alunoId)) {
            throw new RegistroNaoEncontradoException("Aluno", alunoId);
        }
        return matriculaRepository.findByAlunoIdOrderByDataMatriculaDesc(alunoId).stream()
                .map(this::paraMeuCursoDTO)
                .toList();
    }

    /**
     * Monta o item de "Meus cursos" de uma matrícula: calcula o progresso (RN02) e, a partir
     * dele, a situação (RN03). Precisa ser chamado dentro de uma transação, pois lê o curso LAZY.
     *
     * @param matricula matrícula já carregada
     * @return dados do curso com progresso e situação calculados
     */
    private MeuCursoDTO paraMeuCursoDTO(Matricula matricula) {
        int progresso = progressoService.calcularProgresso(matricula).progresso();
        return new MeuCursoDTO(matricula.getId(), matricula.getCurso().getId(),
                matricula.getCurso().getTitulo(), matricula.getDataMatricula(),
                progresso, calcularSituacao(matricula, progresso));
    }

    /**
     * Aplica a RN03: CONCLUIDO se o progresso é 100% e a quantidade de quizzes aprovados
     * (nota maior ou igual à nota mínima) é igual à quantidade de quizzes do curso; senão,
     * EM_ANDAMENTO.
     *
     * <p>Por que {@code aprovados == modulosComQuiz}: cada módulo com quiz tem no máximo um
     * resultado por matrícula (refazer substitui a nota), então "aprovado em todos" é o mesmo
     * que "número de aprovados igual ao número de quizzes". Sem quizzes, ambos valem 0 e basta
     * o progresso de 100%.</p>
     *
     * @param matricula matrícula do aluno no curso
     * @param progresso progresso já calculado da matrícula, de 0 a 100
     * @return CONCLUIDO ou EM_ANDAMENTO
     */
    private SituacaoMatricula calcularSituacao(Matricula matricula, int progresso) {
        long modulosComQuiz = questaoRepository.contarModulosComQuiz(matricula.getCurso().getId());
        long aprovados = resultadoQuizRepository.countByMatriculaIdAndNotaGreaterThanEqual(
                matricula.getId(), QuizService.NOTA_MINIMA);
        boolean concluido = progresso == 100 && aprovados == modulosComQuiz;
        return concluido ? SituacaoMatricula.CONCLUIDO : SituacaoMatricula.EM_ANDAMENTO;
    }
}
