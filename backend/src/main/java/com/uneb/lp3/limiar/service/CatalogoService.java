package com.uneb.lp3.limiar.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uneb.lp3.limiar.dto.CursoSaidaDTO;
import com.uneb.lp3.limiar.dto.PaginaDTO;
import com.uneb.lp3.limiar.dto.mapper.CursoMapper;
import com.uneb.lp3.limiar.model.enums.CategoriaCurso;
import com.uneb.lp3.limiar.model.enums.StatusCurso;
import com.uneb.lp3.limiar.repository.CursoRepository;

import lombok.RequiredArgsConstructor;

/**
 * Catálogo de cursos para o aluno (RF03): busca por título e filtro por categoria.
 *
 * <p>Regra no back-end: o catálogo mostra <b>só cursos PUBLICADOS</b>. O status é fixado
 * aqui no service e não vem do cliente; por isso, mesmo chamando a API direto,
 * ninguém vê curso em RASCUNHO ou ARQUIVADO pelo catálogo.</p>
 *
 * <p>Reaproveita a consulta {@code buscarComFiltros} do CursoRepository (filtro no banco
 * e paginação, barema E2) e o CursoMapper.</p>
 */
@Service
@RequiredArgsConstructor
public class CatalogoService {

    private final CursoRepository cursoRepository;
    private final CursoMapper cursoMapper;

    /**
     * Lista os cursos publicados, com paginação, ordenados por título.
     * Texto de título vazio é tratado como "sem filtro".
     *
     * @param titulo    trecho do título (opcional)
     * @param categoria categoria (opcional)
     * @param pagina    número da página, começando em 0
     * @param tamanho   quantidade de registros por página
     * @return a página de cursos publicados no formato da API
     */
    @Transactional(readOnly = true)
    public PaginaDTO<CursoSaidaDTO> listar(String titulo, CategoriaCurso categoria, int pagina, int tamanho) {
        String tituloFiltro = (titulo == null || titulo.isBlank()) ? null : titulo.trim();
        PageRequest paginacao = PageRequest.of(pagina, tamanho, Sort.by("titulo"));

        return PaginaDTO.de(
                cursoRepository.buscarComFiltros(tituloFiltro, categoria, StatusCurso.PUBLICADO, null, paginacao)
                        .map(cursoMapper::paraSaidaDTO));
    }
}