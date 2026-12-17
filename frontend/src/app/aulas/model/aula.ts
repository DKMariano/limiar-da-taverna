/** Aula devolvida pela API (AulaSaidaDTO do back). */
export interface Aula {
  id: number;
  titulo: string;
  ordem: number;
  tipo: string;
  conteudo: string;
  duracaoMinutos: number;
  moduloId: number;
}

/**
 * Campos do formulário, enviados no POST e no PUT (AulaEntradaDTO do back).
 * Não tem id nem moduloId: o módulo vem da URL (RNF27).
 * Os números ficam null enquanto o campo não é preenchido.
 */
export interface AulaEntrada {
  titulo: string;
  ordem: number | null;
  tipo: string;
  conteudo: string;
  duracaoMinutos: number | null;
}

/** Valores do enum TipoAula do back. Para mostrar na tela, use o pipe tipoAula. */
export const TIPOS_AULA = ['VIDEO', 'TEXTO'];
