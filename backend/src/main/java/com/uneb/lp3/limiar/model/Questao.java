package com.uneb.lp3.limiar.model;

import com.uneb.lp3.limiar.model.enums.Alternativa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Questão de múltipla escolha do quiz de um módulo (RF06). Modulo 1:N Questao ({@link #modulo}).
 *
 * <p>As questões só são cadastradas nos dados iniciais (não há endpoint de cadastro).</p>
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
public class Questao {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(length = 500, nullable = false)
    private String enunciado;

    @Column(length = 200, nullable = false)
    private String alternativaA;

    @Column(length = 200, nullable = false)
    private String alternativaB;

    @Column(length = 200, nullable = false)
    private String alternativaC;

    @Column(length = 200, nullable = false)
    private String alternativaD;

    /**
     * Nunca enviada ao front-end: o DTO do aluno leva só o enunciado e as alternativas,
     * e a correção do quiz é feita no back-end.
     */
    @Enumerated(EnumType.STRING)
    @Column(length = 1, nullable = false)
    private Alternativa respostaCorreta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "modulo_id", nullable = false)
    private Modulo modulo;
}
