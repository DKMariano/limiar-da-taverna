package com.uneb.lp3.limiar.dto;

import java.util.List;

import org.springframework.data.domain.Page;

/**
 * Resposta das listagens paginadas (RNF14, barema E2).
 *
 * <p>Usamos este record em vez de devolver o {@code Page} do Spring direto:
 * o JSON fica simples, em português, e com o que o paginador do front precisa.</p>
 *
 * <p>Exemplo de JSON:</p>
 * <pre>
 * { "conteudo": [ ... ], "pagina": 0, "tamanho": 10, "totalElementos": 6, "totalPaginas": 1 }
 * </pre>
 *
 * @param conteudo       registros da página atual
 * @param pagina         número da página atual (começa em 0)
 * @param tamanho        quantidade máxima de registros por página
 * @param totalElementos total de registros encontrados com os filtros
 * @param totalPaginas   total de páginas
 * @param <T>            tipo do DTO listado (ex.: CursoSaidaDTO)
 */
public record PaginaDTO<T>(
        List<T> conteudo,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas) {

    /**
     * Converte o {@code Page} devolvido pelo repository em {@code PaginaDTO}.
     *
     * @param page página devolvida pelo Spring Data
     * @param <T>  tipo do DTO listado
     * @return a mesma página no formato da API
     */
    public static <T> PaginaDTO<T> de(Page<T> page) {
        return new PaginaDTO<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
