package com.uneb.lp3.limiar.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uneb.lp3.limiar.dto.InstrutorDTO;
import com.uneb.lp3.limiar.repository.InstrutorRepository;

import lombok.RequiredArgsConstructor;

/**
 * Consulta de instrutores. Os instrutores vêm só dos dados iniciais (não há cadastro pela tela).
 */
@Service
@RequiredArgsConstructor
public class InstrutorService {

    private final InstrutorRepository instrutorRepository;

    /**
     * Lista todos os instrutores em ordem alfabética (lista curta, sem paginação).
     *
     * @return lista de instrutores
     */
    @Transactional(readOnly = true)
    public List<InstrutorDTO> listar() {
        return instrutorRepository.findAll(Sort.by("nome")).stream()
                .map(InstrutorDTO::de)
                .toList();
    }
}
