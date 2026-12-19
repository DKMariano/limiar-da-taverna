package com.uneb.lp3.limiar.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.uneb.lp3.limiar.dto.MatriculaEntradaDTO;
import com.uneb.lp3.limiar.dto.MatriculaSaidaDTO;
import com.uneb.lp3.limiar.service.MatriculaService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

/**
 * Endpoints de matrícula (RF04): POST /api/matriculas (201) e DELETE /api/matriculas/{id} (204).
 *
 * <p>Só recebe, valida e delega. A RN01 (curso PUBLICADO e matrícula única) fica no MatriculaService.
 * O Integrante 5 acrescenta as rotas de aulas concluídas e quiz em {@code /api/matriculas/{id}/...}.</p>
 */
@RestController
@RequestMapping("/api/matriculas")
@RequiredArgsConstructor
public class MatriculaController {

    private final MatriculaService matriculaService;

    /**
     * POST /api/matriculas. Curso não PUBLICADO ou matrícula repetida → 409 (RN01).
     *
     * @param dto ids do aluno e do curso, validados pelo {@code @Valid}
     * @return matrícula criada (201)
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaSaidaDTO criar(@RequestBody @Valid MatriculaEntradaDTO dto) {
        return matriculaService.criar(dto);
    }

    /**
     * DELETE /api/matriculas/{id}. Cancela a matrícula e apaga o progresso e as notas de quiz dela.
     * Matrícula inexistente → 404.
     *
     * @param id id da matrícula (positivo)
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@PathVariable @Positive(message = "O id deve ser positivo.") Long id) {
        matriculaService.cancelar(id);
    }
}
