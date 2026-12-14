package com.uneb.lp3.limiar.model;

import com.uneb.lp3.limiar.model.enums.TipoAula;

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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Aula de um módulo (RF02). Modulo 1:N Aula ({@link #modulo}).
 *
 * <p>RN04: a ordem da aula é única dentro de cada módulo. A restrição
 * (modulo_id, ordem) garante isso no banco; o service verifica antes
 * para devolver uma mensagem clara.</p>
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "modulo_id", "ordem" }))
public class Aula {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(length = 100, nullable = false)
    private String titulo;

    /** Posição da aula dentro do módulo (única no módulo, RN04). */
    @Column(nullable = false)
    private Integer ordem;

    @Enumerated(EnumType.STRING)
    @Column(length = 10, nullable = false)
    private TipoAula tipo;

    /** URL do vídeo (tipo VIDEO) ou texto da aula (tipo TEXTO). */
    @Column(length = 2000, nullable = false)
    private String conteudo;

    @Column(nullable = false)
    private Integer duracaoMinutos;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "modulo_id", nullable = false)
    private Modulo modulo;
}
