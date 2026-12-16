package com.uneb.lp3.limiar.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uneb.lp3.limiar.dto.AulaConcluidaEntradaDTO;
import com.uneb.lp3.limiar.dto.ProgressoDTO;
import com.uneb.lp3.limiar.exception.RegistroNaoEncontradoException;
import com.uneb.lp3.limiar.exception.RegraNegocioException;
import com.uneb.lp3.limiar.model.Aula;
import com.uneb.lp3.limiar.model.AulaConcluida;
import com.uneb.lp3.limiar.model.Matricula;
import com.uneb.lp3.limiar.repository.AulaConcluidaRepository;
import com.uneb.lp3.limiar.repository.AulaRepository;
import com.uneb.lp3.limiar.repository.MatriculaRepository;

import lombok.RequiredArgsConstructor;

/**
 * Regras do progresso do aluno (RF05 e RN02).
 *
 * <p>RN02: progresso = (aulas concluídas ÷ total de aulas do curso) × 100. Marcar a mesma
 * aula duas vezes não altera o progresso: se o registro já existe, o service não grava
 * de novo e também não devolve erro. O progresso nunca é gravado em coluna alguma;
 * é calculado a cada chamada a partir das contagens do banco.</p>
 *
 * <p>Ordem das verificações em {@link #marcarConcluida}: matrícula existe (404) → aula
 * existe (404) → aula pertence ao curso da matrícula (409) → grava, se ainda não existe.</p>
 *
 * <p>{@code @RequiredArgsConstructor} (Lombok): gera o construtor com os campos {@code final};
 * o Spring usa esse construtor para injetar os repositories.</p>
 */
@Service
@RequiredArgsConstructor
public class ProgressoService {

    private final MatriculaRepository matriculaRepository;
    private final AulaRepository aulaRepository;
    private final AulaConcluidaRepository aulaConcluidaRepository;

    /**
     * Marca a aula como concluída na matrícula e devolve o progresso atualizado (RF05).
     *
     * <p>RN02: se a aula já estava concluída, nada é gravado e o resultado é o mesmo
     * (200 nos dois casos). A contagem do progresso vem depois do {@code save}: o Hibernate
     * faz o flush automático antes da consulta, então a aula recém-marcada já é contada.</p>
     *
     * @param matriculaId id da matrícula, vindo da URL
     * @param dto         id da aula a concluir, já validado
     * @return progresso da matrícula depois da marcação
     */
    @Transactional
    public ProgressoDTO marcarConcluida(Long matriculaId, AulaConcluidaEntradaDTO dto) {
        Matricula matricula = buscarMatricula(matriculaId);
        Aula aula = buscarAula(dto.aulaId());

        if (!aula.getModulo().getCurso().getId().equals(matricula.getCurso().getId())) {
            throw new RegraNegocioException("Esta aula não pertence ao curso da matrícula.");
        }
        if (!aulaConcluidaRepository.existsByMatriculaIdAndAulaId(matricula.getId(), aula.getId())) {
            AulaConcluida concluida = new AulaConcluida();
            concluida.setMatricula(matricula);
            concluida.setAula(aula);
            concluida.setDataConclusao(LocalDateTime.now());
            aulaConcluidaRepository.save(concluida);
        }
        return calcularProgresso(matricula);
    }

    /**
     * Lista os ids das aulas já concluídas na matrícula, em ordem crescente.
     *
     * @param matriculaId id da matrícula
     * @return ids das aulas concluídas (lista vazia se nenhuma foi concluída)
     */
    @Transactional(readOnly = true)
    public List<Long> listarConcluidas(Long matriculaId) {
        buscarMatricula(matriculaId);
        return aulaConcluidaRepository.buscarIdsDasAulas(matriculaId);
    }

    /**
     * Calcula o progresso da matrícula (RN02). É público porque a tela "Meus cursos" (RF07)
     * reaproveita este cálculo.
     *
     * <p>Não tem {@code @Transactional} próprio: é sempre chamado de dentro de um método
     * transacional, que já mantém a sessão aberta para ler o curso da matrícula (LAZY).
     * A divisão é inteira (arredonda para baixo) e, sem aulas no curso, o progresso é 0.</p>
     *
     * @param matricula matrícula a calcular, já carregada
     * @return progresso com contagens e percentual
     */
    public ProgressoDTO calcularProgresso(Matricula matricula) {
        long total = aulaRepository.countByModuloCursoId(matricula.getCurso().getId());
        long concluidas = aulaConcluidaRepository.countByMatriculaId(matricula.getId());
        int progresso = (total == 0) ? 0 : (int) (concluidas * 100 / total);
        return new ProgressoDTO(matricula.getId(), concluidas, total, progresso);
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
     * Busca a aula pelo id ou lança 404.
     *
     * @param id id da aula informado no DTO
     * @return entidade encontrada
     */
    private Aula buscarAula(Long id) {
        return aulaRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Aula", id));
    }
}
