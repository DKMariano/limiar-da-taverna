package com.uneb.lp3.limiar.model;

import java.time.LocalDateTime;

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
 * Nota do aluno (pela matrícula) no quiz de um módulo (RF06).
 * Necessária para a RN03: o curso só é Concluído com nota mínima em todos os quizzes.
 *
 * <p>Uma linha por matrícula e módulo (restrição única). Se o aluno refizer o quiz,
 * o service atualiza a nota dessa linha: vale a última tentativa.</p>
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "matricula_id", "modulo_id" }))
public class ResultadoQuiz {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "matricula_id", nullable = false)
    private Matricula matricula;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "modulo_id", nullable = false)
    private Modulo modulo;

    /**
     * Percentual de acertos, de 0 a 100 (ex.: 3 de 4 = 75). Aprovação: 70 ou mais (RN03).
     * Calculada pela correção automática; nunca vem do cliente (RNF27).
     */
    @Column(nullable = false)
    private Integer nota;

    /** Data e hora da última tentativa, preenchida pelo service. */
    @Column(nullable = false)
    private LocalDateTime dataRealizacao;
}
