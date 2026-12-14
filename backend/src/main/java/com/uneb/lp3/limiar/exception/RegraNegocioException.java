package com.uneb.lp3.limiar.exception;

/**
 * Lançada pelo service quando uma regra de negócio (RN) é violada.
 * O {@link TratadorGlobalExcecoes} transforma em resposta HTTP 409 (Conflict),
 * com a mensagem escrita aqui, que o front-end mostra ao usuário.
 *
 * <p>Exemplos de uso no service:</p>
 * <pre>
 * throw new RegraNegocioException("Só é possível matricular-se em curso publicado.");          // RN01
 * throw new RegraNegocioException("Curso com matrículas não pode ser excluído. Arquive-o.");   // RN04
 * </pre>
 */
public class RegraNegocioException extends RuntimeException {

    /**
     * @param mensagem explicação da regra violada, em português, para o usuário final
     */
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
