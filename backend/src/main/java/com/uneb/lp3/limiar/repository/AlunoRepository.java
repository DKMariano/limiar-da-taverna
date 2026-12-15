package com.uneb.lp3.limiar.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uneb.lp3.limiar.model.Aluno;

/**
 * Acesso aos dados de Aluno.
 * Usado também pelos Integrantes 4 (matrícula) e 5 (meus cursos) para buscar o aluno pelo id.
 */
public interface AlunoRepository extends JpaRepository<Aluno, Long> {
}
