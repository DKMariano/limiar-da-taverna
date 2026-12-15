package com.uneb.lp3.limiar.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uneb.lp3.limiar.dto.AlunoDTO;
import com.uneb.lp3.limiar.repository.AlunoRepository;

import lombok.RequiredArgsConstructor;

/**
 * Consulta de alunos. Os alunos vêm só dos dados iniciais (não há cadastro nem login).
 */
@Service
@RequiredArgsConstructor
public class AlunoService {

    private final AlunoRepository alunoRepository;

    /**
     * Lista todos os alunos em ordem alfabética (lista curta, sem paginação).
     *
     * @return lista de alunos
     */
    @Transactional(readOnly = true)
    public List<AlunoDTO> listar() {
        return alunoRepository.findAll(Sort.by("nome")).stream()
                .map(AlunoDTO::de)
                .toList();
    }
}
