package com.uneb.lp3.limiar.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.uneb.lp3.limiar.dto.CursoSaidaDTO;
import com.uneb.lp3.limiar.dto.PaginaDTO;
import com.uneb.lp3.limiar.model.enums.CategoriaCurso;
import com.uneb.lp3.limiar.service.CatalogoService;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

/**
 * Endpoint do catálogo de cursos (RF03). Só recebe, valida e delega ao CatalogoService (RNF02).
 *
 * <p>Diferente de GET /api/cursos (tela de administração), aqui não existe o parâmetro
 * {@code status}: o service sempre filtra por PUBLICADO.</p>
 *
 * <table>
 *   <caption>Endpoints</caption>
 *   <tr><td>GET /api/catalogo</td><td>cursos publicados, com busca, filtro e paginação</td><td>200</td></tr>
 * </table>
 */
@RestController
@RequestMapping("/api/catalogo")
@RequiredArgsConstructor
public class CatalogoController {

    private final CatalogoService catalogoService;

    /**
     * Exemplo: GET /api/catalogo?titulo=mesa&amp;categoria=MESTRAGEM&amp;pagina=0&amp;tamanho=10
     * Todos os parâmetros são opcionais.
     *
     * @param titulo    trecho do título
     * @param categoria categoria
     * @param pagina    número da página (padrão 0)
     * @param tamanho   registros por página (padrão 10, máximo 50)
     * @return página de cursos publicados (200)
     */
    @GetMapping
    public PaginaDTO<CursoSaidaDTO> listar(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) CategoriaCurso categoria,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "A página não pode ser negativa.") int pagina,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "O tamanho mínimo da página é 1.")
            @Max(value = 50, message = "O tamanho máximo da página é 50.") int tamanho) {
        return catalogoService.listar(titulo, categoria, pagina, tamanho);
    }
}
