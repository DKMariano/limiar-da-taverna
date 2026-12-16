package com.uneb.lp3.limiar.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uneb.lp3.limiar.dto.AlunoDTO;
import com.uneb.lp3.limiar.dto.MeuCursoDTO;
import com.uneb.lp3.limiar.service.AlunoService;
import com.uneb.lp3.limiar.service.MeusCursosService;

import jakarta.validation.constraints.Positive;

import lombok.RequiredArgsConstructor;

/**
 * Endpoint de consulta de alunos: GET /api/alunos (200).
 *
 * <p>Também expõe GET /api/alunos/{alunoId}/matriculas ("meus cursos", RF07).</p>
 */
@RestController
@RequestMapping("/api/alunos")
@RequiredArgsConstructor
public class AlunoController {

    private final AlunoService alunoService;
    private final MeusCursosService meusCursosService;

    /**
     * GET /api/alunos
     *
     * @return lista de alunos em ordem alfabética (200)
     */
    @GetMapping
    public List<AlunoDTO> listar() {
        return alunoService.listar();
    }

    /**
     * GET /api/alunos/{alunoId}/matriculas: "Meus cursos" do aluno (RF07), do mais recente para o
     * mais antigo, cada um com progresso (RN02) e situação (RN03) calculados a cada chamada.
     *
     * <p>Respostas: 200 com a lista (vazia se o aluno não tiver matrículas); 400 se o id for
     * menor ou igual a zero ou não for numérico; 404 se o aluno não existir.</p>
     *
     * @param alunoId id do aluno (positivo)
     * @return cursos do aluno com progresso e situação (200)
     */
    @GetMapping("/{alunoId}/matriculas")
    public List<MeuCursoDTO> listarMatriculas(
            @PathVariable @Positive(message = "O id do aluno deve ser positivo.") Long alunoId) {
        return meusCursosService.listar(alunoId);
    }
}
