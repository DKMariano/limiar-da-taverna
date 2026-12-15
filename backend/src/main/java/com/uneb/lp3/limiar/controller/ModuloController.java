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

import com.uneb.lp3.limiar.dto.ModuloEntradaDTO;
import com.uneb.lp3.limiar.dto.ModuloSaidaDTO;
import com.uneb.lp3.limiar.service.ModuloService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

/**
 * Endpoints REST de Módulo (RF02). Só recebe, valida e delega ao ModuloService (RNF02).
 *
 * <p>O {@code @RequestMapping("/api")} fica na classe porque os endereços começam
 * de dois jeitos: {@code /cursos/{cursoId}/modulos} (módulos de um curso)
 * e {@code /modulos/{id}} (um módulo).</p>
 *
 * <table>
 *   <caption>Endpoints</caption>
 *   <tr><td>GET    /api/cursos/{cursoId}/modulos</td><td>lista os módulos do curso</td><td>200</td></tr>
 *   <tr><td>POST   /api/cursos/{cursoId}/modulos</td><td>cria módulo no curso</td><td>201</td></tr>
 *   <tr><td>GET    /api/modulos/{id}</td><td>busca um módulo</td><td>200</td></tr>
 *   <tr><td>PUT    /api/modulos/{id}</td><td>edita</td><td>200</td></tr>
 *   <tr><td>DELETE /api/modulos/{id}</td><td>exclui (com as aulas)</td><td>204</td></tr>
 * </table>
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ModuloController {

    private final ModuloService moduloService;

    /**
     * GET /api/cursos/{cursoId}/modulos
     *
     * @param cursoId id do curso (positivo)
     * @return módulos do curso, em ordem (200)
     */
    @GetMapping("/cursos/{cursoId}/modulos")
    public List<ModuloSaidaDTO> listarPorCurso(
            @PathVariable @Positive(message = "O id do curso deve ser positivo.") Long cursoId) {
        return moduloService.listarPorCurso(cursoId);
    }

    /**
     * POST /api/cursos/{cursoId}/modulos
     *
     * @param cursoId id do curso (positivo)
     * @param dto     dados do módulo, validados pelo {@code @Valid}
     * @return módulo criado (201)
     */
    @PostMapping("/cursos/{cursoId}/modulos")
    @ResponseStatus(HttpStatus.CREATED)
    public ModuloSaidaDTO criar(
            @PathVariable @Positive(message = "O id do curso deve ser positivo.") Long cursoId,
            @RequestBody @Valid ModuloEntradaDTO dto) {
        return moduloService.criar(cursoId, dto);
    }

    /**
     * GET /api/modulos/{id}
     *
     * @param id id do módulo (positivo)
     * @return dados do módulo (200)
     */
    @GetMapping("/modulos/{id}")
    public ModuloSaidaDTO buscarPorId(
            @PathVariable @Positive(message = "O id deve ser positivo.") Long id) {
        return moduloService.buscarPorId(id);
    }

    /**
     * PUT /api/modulos/{id}
     *
     * @param id  id do módulo (positivo)
     * @param dto novos dados, validados pelo {@code @Valid}
     * @return módulo atualizado (200)
     */
    @PutMapping("/modulos/{id}")
    public ModuloSaidaDTO atualizar(
            @PathVariable @Positive(message = "O id deve ser positivo.") Long id,
            @RequestBody @Valid ModuloEntradaDTO dto) {
        return moduloService.atualizar(id, dto);
    }

    /**
     * DELETE /api/modulos/{id}
     *
     * @param id id do módulo (positivo)
     */
    @DeleteMapping("/modulos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable @Positive(message = "O id deve ser positivo.") Long id) {
        moduloService.excluir(id);
    }
}
