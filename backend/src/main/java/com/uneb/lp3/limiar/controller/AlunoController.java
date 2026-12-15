package com.uneb.lp3.limiar.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uneb.lp3.limiar.dto.AlunoDTO;
import com.uneb.lp3.limiar.service.AlunoService;

import lombok.RequiredArgsConstructor;

/**
 * Endpoint de consulta de alunos: GET /api/alunos (200).
 *
 * <p>O Integrante 5 acrescenta aqui o GET /api/alunos/{id}/matriculas ("meus cursos", RF07).</p>
 */
@RestController
@RequestMapping("/api/alunos")
@RequiredArgsConstructor
public class AlunoController {

    private final AlunoService alunoService;

    /**
     * GET /api/alunos
     *
     * @return lista de alunos em ordem alfabética (200)
     */
    @GetMapping
    public List<AlunoDTO> listar() {
        return alunoService.listar();
    }
}
