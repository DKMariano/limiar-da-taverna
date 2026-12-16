package com.uneb.lp3.limiar.service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uneb.lp3.limiar.dto.QuestaoDTO;
import com.uneb.lp3.limiar.dto.RespostaQuestaoDTO;
import com.uneb.lp3.limiar.dto.ResultadoQuizEntradaDTO;
import com.uneb.lp3.limiar.dto.ResultadoQuizSaidaDTO;
import com.uneb.lp3.limiar.exception.RegistroNaoEncontradoException;
import com.uneb.lp3.limiar.exception.RegraNegocioException;
import com.uneb.lp3.limiar.model.Matricula;
import com.uneb.lp3.limiar.model.Modulo;
import com.uneb.lp3.limiar.model.Questao;
import com.uneb.lp3.limiar.model.ResultadoQuiz;
import com.uneb.lp3.limiar.repository.MatriculaRepository;
import com.uneb.lp3.limiar.repository.ModuloRepository;
import com.uneb.lp3.limiar.repository.QuestaoRepository;
import com.uneb.lp3.limiar.repository.ResultadoQuizRepository;

import lombok.RequiredArgsConstructor;

/**
 * Regras do quiz por módulo (RF06): entrega as questões e corrige as respostas no back-end.
 *
 * <p>Esta é a única camada que conhece a resposta correta. Na saída, as questões viram
 * {@link QuestaoDTO}, que não tem esse campo. Acertos, nota e aprovação são sempre
 * calculados aqui e nunca vêm do JSON.</p>
 *
 * <p>{@code @RequiredArgsConstructor} (Lombok): gera o construtor com os campos {@code final};
 * o Spring usa esse construtor para injetar os repositories.</p>
 */
@Service
@RequiredArgsConstructor
public class QuizService {

    /** Percentual mínimo de aprovação em um quiz (RN03). */
    public static final int NOTA_MINIMA = 70;

    private final MatriculaRepository matriculaRepository;
    private final ModuloRepository moduloRepository;
    private final QuestaoRepository questaoRepository;
    private final ResultadoQuizRepository resultadoQuizRepository;

    /**
     * Lista as questões do quiz de um módulo, sem a resposta correta.
     *
     * <p>Módulo inexistente é erro (404). Módulo que existe e não tem quiz não é erro:
     * devolve lista vazia (200).</p>
     *
     * @param moduloId id do módulo, vindo da URL
     * @return questões do módulo em ordem de id; lista vazia se o módulo não tem quiz
     */
    @Transactional(readOnly = true)
    public List<QuestaoDTO> listarQuestoes(Long moduloId) {
        if (!moduloRepository.existsById(moduloId)) {
            throw new RegistroNaoEncontradoException("Módulo", moduloId);
        }
        return questaoRepository.findByModuloIdOrderById(moduloId).stream()
                .map(QuestaoDTO::de)
                .toList();
    }

    /**
     * Corrige o quiz de um módulo e grava a nota da matrícula.
     *
     * <p>Ordem das verificações: matrícula existe (404) → módulo existe (404) → módulo é do
     * curso da matrícula (409) → módulo tem quiz (409) → e, para cada resposta, a questão é
     * do módulo (409) e ainda não foi respondida neste envio (409).</p>
     *
     * <p>Questão repetida é recusada porque cada resposta certa soma 1 acerto. Sem essa
     * verificação, repetir uma questão certa faria a nota passar de 100, e enviar a mesma
     * questão com A, B, C e D garantiria um acerto sem saber a resposta. Nos dois casos o
     * aluno seria aprovado indevidamente, o que quebraria a RN03.</p>
     *
     * <p>A nota é sobre o total de questões do módulo, então questão sem resposta conta como
     * erro. Há no máximo um resultado por matrícula e módulo: se já existe, o mesmo registro
     * é atualizado (vale a última tentativa). Qualquer 409 acontece antes do {@code save},
     * então um envio recusado não altera a nota anterior.</p>
     *
     * @param matriculaId id da matrícula, vindo da URL
     * @param dto         módulo e respostas do aluno, já validados
     * @return acertos, total de questões, nota e se o aluno foi aprovado
     */
    @Transactional
    public ResultadoQuizSaidaDTO corrigir(Long matriculaId, ResultadoQuizEntradaDTO dto) {
        Matricula matricula = buscarMatricula(matriculaId);
        Modulo modulo = buscarModulo(dto.moduloId());

        if (!modulo.getCurso().getId().equals(matricula.getCurso().getId())) {
            throw new RegraNegocioException("Este módulo não pertence ao curso da matrícula.");
        }

        List<Questao> questoes = questaoRepository.findByModuloIdOrderById(modulo.getId());
        if (questoes.isEmpty()) {
            throw new RegraNegocioException("Este módulo não tem quiz.");
        }

        Map<Long, Questao> questoesPorId = questoes.stream()
                .collect(Collectors.toMap(Questao::getId, questao -> questao));
        Set<Long> jaRespondidas = new HashSet<>();
        int acertos = 0;

        for (RespostaQuestaoDTO resposta : dto.respostas()) {
            Questao questao = questoesPorId.get(resposta.questaoId());
            if (questao == null) {
                throw new RegraNegocioException(
                        "A questão " + resposta.questaoId() + " não pertence a este módulo.");
            }
            // add() devolve false quando o id já está no conjunto.
            if (!jaRespondidas.add(questao.getId())) {
                throw new RegraNegocioException(
                        "A questão " + questao.getId() + " foi respondida mais de uma vez.");
            }
            // Enums se comparam com ==: cada valor (A, B, C, D) é um único objeto na JVM.
            if (resposta.alternativa() == questao.getRespostaCorreta()) {
                acertos++;
            }
        }

        int totalQuestoes = questoes.size();
        int nota = acertos * 100 / totalQuestoes;

        ResultadoQuiz resultado = resultadoQuizRepository
                .findByMatriculaIdAndModuloId(matricula.getId(), modulo.getId())
                .orElseGet(ResultadoQuiz::new);
        resultado.setMatricula(matricula);
        resultado.setModulo(modulo);
        resultado.setNota(nota);
        resultado.setDataRealizacao(LocalDateTime.now());
        resultadoQuizRepository.save(resultado);

        return new ResultadoQuizSaidaDTO(
                matricula.getId(), modulo.getId(), acertos, totalQuestoes, nota, nota >= NOTA_MINIMA);
    }

    /**
     * Busca a matrícula pelo id ou lança 404.
     *
     * @param id id da matrícula informado na URL
     * @return entidade encontrada
     */
    private Matricula buscarMatricula(Long id) {
        return matriculaRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Matrícula", id));
    }

    /**
     * Busca o módulo pelo id ou lança 404.
     *
     * @param id id do módulo informado no DTO
     * @return entidade encontrada
     */
    private Modulo buscarModulo(Long id) {
        return moduloRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Módulo", id));
    }
}
