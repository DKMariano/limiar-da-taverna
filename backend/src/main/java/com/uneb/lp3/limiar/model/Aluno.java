package com.uneb.lp3.limiar.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Aluno: quem se matricula e assiste aos cursos.
 *
 * <p>Aluno N:N Curso através de {@link Matricula}.</p>
 *
 * <p>Não há login: o aluno "atual" é escolhido num seletor na barra superior do front-end.</p>
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
public class Aluno {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(length = 100, nullable = false)
    private String nome;

    /** Único: não pode haver dois alunos com o mesmo e-mail. */
    @Column(length = 100, nullable = false, unique = true)
    private String email;
}
