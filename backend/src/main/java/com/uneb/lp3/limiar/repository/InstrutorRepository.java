package com.uneb.lp3.limiar.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uneb.lp3.limiar.model.Instrutor;

/**
 * Acesso aos dados de Instrutor. Usado para validar o instrutor informado no curso.
 */
public interface InstrutorRepository extends JpaRepository<Instrutor, Long> {
}

