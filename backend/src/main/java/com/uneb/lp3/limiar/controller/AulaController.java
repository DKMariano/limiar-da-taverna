package com.uneb.lp3.limiar.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.uneb.lp3.limiar.dto.AulaEntradaDTO;
import com.uneb.lp3.limiar.dto.AulaSaidaDTO;
import com.uneb.lp3.limiar.service.AulaService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

/**
 * Endpoints REST de Aula (RF02). Só recebe, valida e delega ao AulaService (RNF02).
 * A RN04 (ordem única no módulo) é verificada no service.
 *
 * <table>
 *   <caption>Endpoints</caption>
 *   <tr><td>GET    /api/modulos/{moduloId}/aulas</td><td>lista as aulas do módulo</td><td>200</td></tr>
 *   <tr><td>POST   /api/modulos/{moduloId}/aulas</td><td>cria aula no módulo (409 se a ordem repetir)</td><td>201</td></tr>
 *   <tr><td>GET    /api/aulas/{id}</td><td>busca uma aula</td><td>200</td></tr>
 *   <tr><td>PUT    /api/aulas/{id}</td><td>edita (409 se a ordem repetir)</td><td>200</td></tr>
 *   <tr><td>DELETE /api/aulas/{id}</td><td>exclui</td><td>204</td></tr>
 * </table>
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AulaController {

    private final AulaService aulaService;

    /**
     * GET /api/modulos/{moduloId}/aulas
     *
     * @param moduloId id do módulo (positivo)
     * @return aulas do módulo, em ordem (200)
     */
    @GetMapping("/modulos/{moduloId}/aulas")
    public List<AulaSaidaDTO> listarPorModulo(
            @PathVariable @Positive(message = "O id do módulo deve ser positivo.") Long moduloId) {
        return aulaService.listarPorModulo(moduloId);
    }

    /**
     * POST /api/modulos/{moduloId}/aulas
     *
     * @param moduloId id do módulo (positivo)
     * @param dto      dados da aula, validados pelo {@code @Valid}
     * @return aula criada (201)
     */
    @PostMapping("/modulos/{moduloId}/aulas")
    @ResponseStatus(HttpStatus.CREATED)
    public AulaSaidaDTO criar(
            @PathVariable @Positive(message = "O id do módulo deve ser positivo.") Long moduloId,
            @RequestBody @Valid AulaEntradaDTO dto) {
        return aulaService.criar(moduloId, dto);
    }

    /**
     * GET /api/aulas/{id}
     *
     * @param id id da aula (positivo)
     * @return dados da aula (200)
     */
    @GetMapping("/aulas/{id}")
    public AulaSaidaDTO buscarPorId(
            @PathVariable @Positive(message = "O id deve ser positivo.") Long id) {
        return aulaService.buscarPorId(id);
    }

    /**
     * PUT /api/aulas/{id}
     *
     * @param id  id da aula (positivo)
     * @param dto novos dados, validados pelo {@code @Valid}
     * @return aula atualizada (200)
     */
    @PutMapping("/aulas/{id}")
    public AulaSaidaDTO atualizar(
            @PathVariable @Positive(message = "O id deve ser positivo.") Long id,
            @RequestBody @Valid AulaEntradaDTO dto) {
        return aulaService.atualizar(id, dto);
    }

    /**
     * DELETE /api/aulas/{id}
     *
     * @param id id da aula (positivo)
     */
    @DeleteMapping("/aulas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable @Positive(message = "O id deve ser positivo.") Long id) {
        aulaService.excluir(id);
    }
}
