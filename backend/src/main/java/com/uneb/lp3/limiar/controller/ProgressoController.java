package com.uneb.lp3.limiar.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uneb.lp3.limiar.dto.AulaConcluidaEntradaDTO;
import com.uneb.lp3.limiar.dto.ProgressoDTO;
import com.uneb.lp3.limiar.service.ProgressoService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

/**
 * Endpoints REST do progresso do aluno (RF05 e RN02). Só recebe, valida e delega ao
 * ProgressoService (RNF02); nenhuma regra de negócio e nenhum repository aqui.
 *
 * <p>O {@code @RequestMapping("/api")} fica na classe porque o recurso é "aulas concluídas
 * de uma matrícula", e o endereço completo ({@code /matriculas/{matriculaId}/aulas-concluidas})
 * é escrito em cada método. Isso não conflita com o MatriculaController, que usa
 * {@code @RequestMapping("/api/matriculas")} e só tem o POST na raiz ({@code POST /api/matriculas}):
 * o Spring escolhe o método pelo endereço completo e pelo verbo HTTP, e as rotas
 * {@code /api/matriculas/{matriculaId}/aulas-concluidas} não existem naquele controller.</p>
 *
 * <table>
 *   <caption>Endpoints</caption>
 *   <tr><td>POST /api/matriculas/{matriculaId}/aulas-concluidas</td><td>marca a aula como concluída e devolve o progresso</td><td>200</td></tr>
 *   <tr><td>GET  /api/matriculas/{matriculaId}/aulas-concluidas</td><td>lista os ids das aulas concluídas</td><td>200</td></tr>
 * </table>
 *
 * <p>Por que o POST responde 200 e não 201: marcar uma aula que já estava concluída não é
 * erro nem cria um novo registro (RN02); o resultado é o mesmo progresso. Por isso não há
 * {@code @ResponseStatus(CREATED)}.</p>
 *
 * <p>Erros, todos montados pelo TratadorGlobalExcecoes:</p>
 * <ul>
 *   <li>400: id da matrícula menor ou igual a zero, ou {@code aulaId} nulo ou não positivo
 *       (resposta "Parâmetro inválido." com as mensagens de cada validação);</li>
 *   <li>404: matrícula ou aula inexistente;</li>
 *   <li>409: aula de outro curso (não pertence ao curso da matrícula).</li>
 * </ul>
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProgressoController {

    private final ProgressoService progressoService;

    /**
     * POST /api/matriculas/{matriculaId}/aulas-concluidas. Marcar a mesma aula de novo
     * não altera o progresso e também responde 200 (RN02).
     *
     * @param matriculaId id da matrícula (positivo)
     * @param dto         id da aula concluída, validado pelo {@code @Valid}
     * @return progresso da matrícula depois da marcação (200)
     */
    @PostMapping("/matriculas/{matriculaId}/aulas-concluidas")
    public ProgressoDTO marcarConcluida(
            @PathVariable @Positive(message = "O id da matrícula deve ser positivo.") Long matriculaId,
            @RequestBody @Valid AulaConcluidaEntradaDTO dto) {
        return progressoService.marcarConcluida(matriculaId, dto);
    }

    /**
     * GET /api/matriculas/{matriculaId}/aulas-concluidas
     *
     * @param matriculaId id da matrícula (positivo)
     * @return ids das aulas concluídas, em ordem crescente; lista vazia se não houver (200)
     */
    @GetMapping("/matriculas/{matriculaId}/aulas-concluidas")
    public List<Long> listarConcluidas(
            @PathVariable @Positive(message = "O id da matrícula deve ser positivo.") Long matriculaId) {
        return progressoService.listarConcluidas(matriculaId);
    }
}
