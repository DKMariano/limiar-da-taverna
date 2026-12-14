package com.uneb.lp3.limiar.model.enums;

/**
 * Situação de um curso na plataforma (RF01).
 */
public enum StatusCurso {

    /** Curso em construção: não aparece no catálogo e não aceita matrículas. Status inicial. */
    RASCUNHO,

    /** Aparece no catálogo (RF03) e é o único status que aceita matrículas (RN01). */
    PUBLICADO,

    /** Curso encerrado. Usado no lugar da exclusão quando o curso tem matrículas (RN04). */
    ARQUIVADO
}
