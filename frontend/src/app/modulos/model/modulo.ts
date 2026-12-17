/** Módulo devolvido pela API (ModuloSaidaDTO do back). */
export interface Modulo {
  id: number;
  titulo: string;
  ordem: number;
  cursoId: number;
}

/**
 * Campos do formulário, enviados no POST e no PUT (ModuloEntradaDTO do back).
 * Não tem id nem cursoId: o curso vem da URL (RNF27).
 * A ordem fica null enquanto o campo não é preenchido.
 */
export interface ModuloEntrada {
  titulo: string;
  ordem: number | null;
}
