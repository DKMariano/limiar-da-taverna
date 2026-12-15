package com.uneb.lp3.limiar.exception;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.uneb.lp3.limiar.dto.ErroResposta;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

/**
 * Tratamento global de erros da API (RNF13, RNF18, RNF19; critério E3 do barema).
 *
 * <p>Qualquer exceção lançada por um controller ou service chega aqui e vira
 * uma resposta JSON {@link ErroResposta}, com o código HTTP correto e
 * mensagem em português. Assim nenhum controller precisa de try/catch.</p>
 *
 * <table>
 *   <caption>Exceção → código HTTP</caption>
 *   <tr><td>RegistroNaoEncontradoException</td><td>404</td></tr>
 *   <tr><td>RegraNegocioException</td><td>409</td></tr>
 *   <tr><td>Erros de validação (@Valid no corpo, id inválido)</td><td>400</td></tr>
 *   <tr><td>JSON malformado ou valor de enum inexistente</td><td>400</td></tr>
 *   <tr><td>Violação de restrição do banco (unique, chave estrangeira)</td><td>409</td></tr>
 *   <tr><td>Erros do próprio Spring (URL inexistente, método errado...)</td><td>o código que o Spring definir</td></tr>
 *   <tr><td>Qualquer outro erro</td><td>500, sem stack trace na resposta</td></tr>
 * </table>
 */
@Slf4j
@RestControllerAdvice
public class TratadorGlobalExcecoes {

    /**
     * Registro buscado pelo id não existe.
     *
     * @param ex exceção lançada pelo service
     * @return corpo do erro com status 404
     */
    @ExceptionHandler(RegistroNaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErroResposta tratarRegistroNaoEncontrado(RegistroNaoEncontradoException ex) {
        return new ErroResposta(404, ex.getMessage(), List.of());
    }

    /**
     * Regra de negócio violada: a mensagem vem do service.
     *
     * @param ex exceção lançada pelo service, com a mensagem da regra
     * @return corpo do erro com status 409
     */
    @ExceptionHandler(RegraNegocioException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErroResposta tratarRegraNegocio(RegraNegocioException ex) {
        return new ErroResposta(409, ex.getMessage(), List.of());
    }

    /**
     * Corpo da requisição reprovado no {@code @Valid} (anotações do DTO, como @NotBlank).
     * Devolve um item por campo: "campo: mensagem".
     *
     * @param ex exceção com a lista de campos reprovados
     * @return corpo do erro com status 400 e os erros por campo
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResposta tratarCorpoInvalido(MethodArgumentNotValidException ex) {
        List<String> erros = ex.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
                .toList();
        return new ErroResposta(400, "Dados inválidos. Corrija os campos indicados.", erros);
    }

    /**
     * Parâmetro de URL reprovado na validação (ex.: id com {@code @Positive} recebendo -1).
     * O Spring pode lançar qualquer uma das duas exceções, conforme o controller;
     * as duas recebem a mesma resposta.
     *
     * @param ex exceção com as validações que falharam
     * @return corpo do erro com status 400
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResposta tratarParametroInvalido(HandlerMethodValidationException ex) {
        List<String> erros = ex.getAllErrors().stream()
                .map(erro -> erro.getDefaultMessage())
                .toList();
        return new ErroResposta(400, "Parâmetro inválido.", erros);
    }

    /**
     * Mesma situação do método anterior, lançada pela validação com {@code @Validated}.
     *
     * @param ex exceção com as violações encontradas
     * @return corpo do erro com status 400
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResposta tratarParametroInvalido(ConstraintViolationException ex) {
        List<String> erros = ex.getConstraintViolations().stream()
                .map(violacao -> violacao.getMessage())
                .toList();
        return new ErroResposta(400, "Parâmetro inválido.", erros);
    }

    /**
     * Parâmetro com tipo errado (ex.: /api/cursos/abc, quando o id deve ser número).
     *
     * @param ex exceção com o nome e o valor do parâmetro
     * @return corpo do erro com status 400
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResposta tratarTipoInvalido(MethodArgumentTypeMismatchException ex) {
        String mensagem = "Valor inválido para o parâmetro '" + ex.getName() + "': " + ex.getValue();
        return new ErroResposta(400, mensagem, List.of());
    }

    /**
     * JSON malformado ou valor que não existe no enum (ex.: categoria "TERROR").
     *
     * @param ex exceção de leitura do corpo da requisição
     * @return corpo do erro com status 400
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResposta tratarJsonInvalido(HttpMessageNotReadableException ex) {
        String mensagem = "Corpo da requisição inválido. Verifique o JSON e os valores dos campos.";
        return new ErroResposta(400, mensagem, List.of());
    }

    /**
     * Restrição do banco violada (unique ou chave estrangeira).
     * Rede de segurança: os services devem verificar as RN antes e lançar
     * RegraNegocioException com uma mensagem mais específica.
     *
     * @param ex exceção do banco
     * @return corpo do erro com status 409
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErroResposta tratarIntegridade(DataIntegrityViolationException ex) {
        String mensagem = "Operação não permitida: o registro está duplicado ou é usado por outros dados.";
        return new ErroResposta(409, mensagem, List.of());
    }

    /**
     * Qualquer outro erro.
     *
     * <p>Erros do próprio Spring (URL inexistente, método HTTP errado, formato não suportado)
     * implementam {@link ErrorResponse} e já trazem o código certo (404, 405, 415...):
     * mantemos esse código com uma mensagem em português.</p>
     *
     * <p>O resto é erro inesperado: registra o stack trace só no log do servidor
     * e devolve 500 com mensagem genérica (RNF19).</p>
     *
     * @param ex qualquer exceção não tratada pelos métodos acima
     * @return resposta com o código adequado e o corpo do erro
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResposta> tratarErroInesperado(Exception ex) {
        if (ex instanceof ErrorResponse erroDoSpring) {
            int status = erroDoSpring.getStatusCode().value();
            String mensagem = switch (status) {
                case 404 -> "Recurso não encontrado. Verifique a URL.";
                case 405 -> "Método HTTP não permitido para esta URL.";
                case 415 -> "Formato não suportado. Envie os dados em JSON.";
                default -> "Requisição inválida.";
            };
            return ResponseEntity.status(status).body(new ErroResposta(status, mensagem, List.of()));
        }

        log.error("Erro inesperado na API", ex);
        String mensagem = "Erro inesperado no servidor. Tente novamente mais tarde.";
        return ResponseEntity.status(500).body(new ErroResposta(500, mensagem, List.of()));
    }
}
