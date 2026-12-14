package com.uneb.lp3.limiar.exception;

/**
 * Lançada pelo service quando um registro buscado pelo id não existe.
 * O {@link TratadorGlobalExcecoes} transforma em resposta HTTP 404.
 *
 * <p>Uso típico no service:</p>
 * <pre>
 * cursoRepository.findById(id)
 *         .orElseThrow(() -&gt; new RegistroNaoEncontradoException("Curso", id));
 * </pre>
 */
public class RegistroNaoEncontradoException extends RuntimeException {

    /**
     * @param entidade nome da entidade, exibido na mensagem (ex.: "Curso", "Aula")
     * @param id       id que não foi encontrado
     */
    public RegistroNaoEncontradoException(String entidade, Long id) {
        super("Registro não encontrado: " + entidade + " com id " + id + ".");
    }
}
