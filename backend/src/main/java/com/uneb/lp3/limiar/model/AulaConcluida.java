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
 * Registro de que o aluno (pela matrícula) concluiu uma aula (RF05).
 *
 * <p>RN02: marcar a mesma aula duas vezes não altera o progresso. A restrição
 * (matricula_id, aula_id) impede o registro repetido; o service verifica antes
 * e não grava de novo.</p>
 *
 * <p>Progresso = (aulas concluídas / total de aulas do curso) x 100, calculado no service.</p>
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "matricula_id", "aula_id" }))
public class AulaConcluida {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "matricula_id", nullable = false)
    private Matricula matricula;

    /** Precisa pertencer ao curso da matrícula (verificado no service). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aula_id", nullable = false)
    private Aula aula;

    /** Preenchida pelo service no momento da conclusão. */
    @Column(nullable = false)
    private LocalDateTime dataConclusao;
}
