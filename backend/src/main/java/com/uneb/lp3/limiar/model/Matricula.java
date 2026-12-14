package com.uneb.lp3.limiar.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Matrícula de um aluno em um curso (RF04): liga Aluno e Curso (Aluno N:N Curso).
 *
 * <p>É uma entidade própria, e não um {@code @ManyToMany}, porque tem dados dela
 * (data) e é referenciada por AulaConcluida e ResultadoQuiz.</p>
 *
 * <p>RN01: no máximo uma matrícula por aluno em cada curso. A restrição
 * (aluno_id, curso_id) garante isso no banco; o service verifica antes.</p>
 *
 * <p>Progresso (RN02) e situação (RN03) não são colunas: são calculados no service.</p>
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "aluno_id", "curso_id" }))
public class Matricula {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;

    /** Preenchida pelo service com a data atual; nunca vem do cliente (RNF27). */
    @Column(nullable = false)
    private LocalDate dataMatricula;
}
