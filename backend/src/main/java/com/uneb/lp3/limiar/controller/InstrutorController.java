package com.uneb.lp3.limiar.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uneb.lp3.limiar.dto.InstrutorDTO;
import com.uneb.lp3.limiar.service.InstrutorService;

import lombok.RequiredArgsConstructor;

/**
 * Endpoint de consulta de instrutores: GET /api/instrutores (200).
 */
@RestController
@RequestMapping("/api/instrutores")
@RequiredArgsConstructor
public class InstrutorController {

    private final InstrutorService instrutorService;

    /**
     * GET /api/instrutores
     *
     * @return lista de instrutores em ordem alfabética (200)
     */
    @GetMapping
    public List<InstrutorDTO> listar() {
        return instrutorService.listar();
    }
}
