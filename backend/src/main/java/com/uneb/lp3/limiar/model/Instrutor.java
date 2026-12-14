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
 * Instrutor: quem cria e ministra os cursos.
 *
 * <p>Instrutor 1:N Curso: a chave estrangeira fica em {@code Curso.instrutor}.</p>
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
public class Instrutor {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(length = 100, nullable = false)
    private String nome;

    /** Único: não pode haver dois instrutores com o mesmo e-mail. */
    @Column(length = 100, nullable = false, unique = true)
    private String email;
}
