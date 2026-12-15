package com.uneb.lp3.limiar.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.uneb.lp3.limiar.dto.MatriculaEntradaDTO;
import com.uneb.lp3.limiar.dto.MatriculaSaidaDTO;
import com.uneb.lp3.limiar.service.MatriculaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Endpoint de matrícula (RF04): POST /api/matriculas (201).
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
}
