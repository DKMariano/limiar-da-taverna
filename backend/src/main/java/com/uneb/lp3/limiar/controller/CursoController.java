package com.uneb.lp3.limiar.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.uneb.lp3.limiar.dto.AlteracaoStatusDTO;
import com.uneb.lp3.limiar.dto.CursoEntradaDTO;
import com.uneb.lp3.limiar.dto.CursoSaidaDTO;
import com.uneb.lp3.limiar.dto.PaginaDTO;
import com.uneb.lp3.limiar.model.enums.CategoriaCurso;
import com.uneb.lp3.limiar.model.enums.StatusCurso;
import com.uneb.lp3.limiar.service.CursoService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

/**
 * Endpoints REST de Curso (RF01).
 *
 * <p>O controller só recebe a requisição, aciona a validação ({@code @Valid},
 * {@code @Positive}) e delega para o service (RNF02). Nenhum repository aqui.</p>
 *
 * <table>
 *   <caption>Endpoints</caption>
 *   <tr><td>GET    /api/cursos</td><td>lista paginada com filtros</td><td>200</td></tr>
 *   <tr><td>GET    /api/cursos/{id}</td><td>busca um curso</td><td>200</td></tr>
 *   <tr><td>POST   /api/cursos</td><td>cria</td><td>201</td></tr>
 *   <tr><td>PUT    /api/cursos/{id}</td><td>edita os campos editáveis</td><td>200</td></tr>
 *   <tr><td>PUT    /api/cursos/{id}/status</td><td>muda o status</td><td>200</td></tr>
 *   <tr><td>DELETE /api/cursos/{id}</td><td>exclui (RN04)</td><td>204</td></tr>
 * </table>
 */
@RestController
@RequestMapping("/api/cursos")
@RequiredArgsConstructor
public class CursoController {

    private final CursoService cursoService;

    /**
     * Exemplo: GET /api/cursos?titulo=mesa&amp;categoria=MESTRAGEM&amp;status=PUBLICADO&amp;instrutorId=2&amp;pagina=0&amp;tamanho=10
     * Todos os parâmetros são opcionais.
     *
     * @param titulo    trecho do título
     * @param categoria categoria
     * @param status    status
     * @param instrutorId ID do instrutor (opcional)
     * @param pagina    número da página (padrão 0)
     * @param tamanho   registros por página (padrão 10, máximo 50)
     * @return página de cursos (200)
     */
    @GetMapping
    public PaginaDTO<CursoSaidaDTO> listar(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) CategoriaCurso categoria,
            @RequestParam(required = false) StatusCurso status,
            @RequestParam(required = false) Long instrutorId,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "A página não pode ser negativa.") int pagina,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "O tamanho mínimo da página é 1.")
            @Max(value = 50, message = "O tamanho máximo da página é 50.") int tamanho) {
        return cursoService.listar(titulo, categoria, status, instrutorId, pagina, tamanho);
    }

    /**
     * GET /api/cursos/{id}
     *
     * @param id id do curso (positivo)
     * @return dados do curso (200)
     */
    @GetMapping("/{id}")
    public CursoSaidaDTO buscarPorId(
            @PathVariable @Positive(message = "O id deve ser positivo.") Long id) {
        return cursoService.buscarPorId(id);
    }

    /**
     * POST /api/cursos
     *
     * @param dto dados do curso, validados pelo {@code @Valid}
     * @return curso criado (201)
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CursoSaidaDTO criar(@RequestBody @Valid CursoEntradaDTO dto) {
        return cursoService.criar(dto);
    }

    /**
     * PUT /api/cursos/{id}
     *
     * @param id  id do curso (positivo)
     * @param dto novos dados, validados pelo {@code @Valid}
     * @return curso atualizado (200)
     */
    @PutMapping("/{id}")
    public CursoSaidaDTO atualizar(
            @PathVariable @Positive(message = "O id deve ser positivo.") Long id,
            @RequestBody @Valid CursoEntradaDTO dto) {
        return cursoService.atualizar(id, dto);
    }

    /**
     * PUT /api/cursos/{id}/status
     *
     * @param id  id do curso (positivo)
     * @param dto novo status
     * @return curso com o status atualizado (200)
     */
    @PutMapping("/{id}/status")
    public CursoSaidaDTO alterarStatus(
            @PathVariable @Positive(message = "O id deve ser positivo.") Long id,
            @RequestBody @Valid AlteracaoStatusDTO dto) {
        return cursoService.alterarStatus(id, dto);
    }

    /**
     * DELETE /api/cursos/{id}. Com matrículas, responde 409 (RN04).
     *
     * @param id id do curso (positivo)
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable @Positive(message = "O id deve ser positivo.") Long id) {
        cursoService.excluir(id);
    }
}