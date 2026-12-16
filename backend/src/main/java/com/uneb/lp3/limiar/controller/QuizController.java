package com.uneb.lp3.limiar.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uneb.lp3.limiar.dto.QuestaoDTO;
import com.uneb.lp3.limiar.dto.ResultadoQuizEntradaDTO;
import com.uneb.lp3.limiar.dto.ResultadoQuizSaidaDTO;
import com.uneb.lp3.limiar.service.QuizService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

/**
 * Endpoints REST do quiz por módulo (RF06). Só recebe, valida e delega ao QuizService (RNF02);
 * nenhuma regra de negócio e nenhum repository aqui.
 *
 * <p>O {@code @RequestMapping("/api")} fica na classe porque os endereços começam de dois
 * jeitos: {@code /modulos/...} (ler as questões) e {@code /matriculas/...} (enviar as respostas).</p>
 *
 * <table>
 *   <caption>Endpoints</caption>
 *   <tr><td>GET  /api/modulos/{moduloId}/questoes</td><td>lista as questões, sem a resposta correta</td><td>200</td></tr>
 *   <tr><td>POST /api/matriculas/{matriculaId}/resultados-quiz</td><td>corrige o quiz e grava a nota</td><td>200</td></tr>
 * </table>
 *
 * <table>
 *   <caption>Erros, todos montados pelo TratadorGlobalExcecoes</caption>
 *   <tr><td>400</td><td>id da URL não positivo, corpo sem módulo ou sem respostas, alternativa fora de A a D</td></tr>
 *   <tr><td>404</td><td>módulo ou matrícula inexistente</td></tr>
 *   <tr><td>409</td><td>módulo de outro curso, módulo sem quiz, questão de outro módulo, questão repetida</td></tr>
 * </table>
 *
 * <p>O POST responde 200 e não 201 porque refazer o quiz atualiza o resultado que já existe.</p>
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    /**
     * GET /api/modulos/{moduloId}/questoes
     *
     * @param moduloId id do módulo (positivo)
     * @return questões do quiz, sem a resposta correta; lista vazia se o módulo não tem quiz (200)
     */
    @GetMapping("/modulos/{moduloId}/questoes")
    public List<QuestaoDTO> listarQuestoes(
            @PathVariable @Positive(message = "O id do módulo deve ser positivo.") Long moduloId) {
        return quizService.listarQuestoes(moduloId);
    }

    /**
     * POST /api/matriculas/{matriculaId}/resultados-quiz
     *
     * @param matriculaId id da matrícula (positivo)
     * @param dto         módulo e respostas do aluno, validados pelo {@code @Valid}
     * @return acertos, nota e se o aluno foi aprovado (200)
     */
    @PostMapping("/matriculas/{matriculaId}/resultados-quiz")
    public ResultadoQuizSaidaDTO corrigir(
            @PathVariable @Positive(message = "O id da matrícula deve ser positivo.") Long matriculaId,
            @RequestBody @Valid ResultadoQuizEntradaDTO dto) {
        return quizService.corrigir(matriculaId, dto);
    }
}
