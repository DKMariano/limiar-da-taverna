package com.uneb.lp3.limiar.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Módulo de um curso (RF02). Agrupa aulas e tem um quiz próprio (RF06).
 *
 * <p>Relacionamentos: Curso 1:N Modulo ({@link #curso}), Modulo 1:N Aula ({@link #aulas})
 * e Modulo 1:N Questao ({@link #questoes}).</p>
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
public class Modulo {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(length = 100, nullable = false)
    private String titulo;

    /** Posição do módulo dentro do curso (1, 2, 3...). */
    @Column(nullable = false)
    private Integer ordem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;

    /** Excluir o módulo exclui suas aulas. */
    @OneToMany(mappedBy = "modulo", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem ASC")
    private List<Aula> aulas = new ArrayList<>();

    /** Questões do quiz do módulo, cadastradas só nos dados iniciais. */
    @OneToMany(mappedBy = "modulo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Questao> questoes = new ArrayList<>();
}
