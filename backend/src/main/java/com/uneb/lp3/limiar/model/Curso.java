package com.uneb.lp3.limiar.model;

import java.util.ArrayList;
import java.util.List;

import com.uneb.lp3.limiar.model.enums.CategoriaCurso;
import com.uneb.lp3.limiar.model.enums.StatusCurso;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Curso da plataforma (RF01).
 *
 * <p>Relacionamentos: Instrutor 1:N Curso ({@link #instrutor}) e Curso 1:N Modulo ({@link #modulos}).</p>
 *
 * <p>Regras ligadas ao curso, implementadas no service:</p>
 * <ul>
 *   <li>RN01: só curso PUBLICADO aceita matrícula;</li>
 *   <li>RN04: curso com matrículas não pode ser excluído, apenas ARQUIVADO.</li>
 * </ul>
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(length = 100, nullable = false)
    private String titulo;

    @Column(length = 1000, nullable = false)
    private String descricao;

    /** Carga horária total, em horas. */
    @Column(nullable = false)
    private Integer cargaHoraria;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private CategoriaCurso categoria;

    /**
     * Todo curso novo começa como RASCUNHO.
     * Campo controlado pelo sistema: não é copiado do JSON na edição (RNF27).
     */
    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private StatusCurso status = StatusCurso.RASCUNHO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "instrutor_id", nullable = false)
    private Instrutor instrutor;

    /** Excluir o curso exclui seus módulos (e, em cascata, aulas e questões). */
    @OneToMany(mappedBy = "curso", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem ASC")
    private List<Modulo> modulos = new ArrayList<>();
}
