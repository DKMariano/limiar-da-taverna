package com.uneb.lp3.limiar.dto;

import java.util.List;

/**
 * Corpo JSON padrão de todas as respostas de erro da API (RNF18 e RNF19).
 *
 * <p>Exemplo de resposta para dados inválidos (400):</p>
 * <pre>
 * {
 *   "status": 400,
 *   "mensagem": "Dados inválidos. Corrija os campos indicados.",
 *   "erros": ["titulo: não deve estar em branco", "cargaHoraria: deve ser maior que 0"]
 * }
 * </pre>
 *
 * <p>O front-end exibe {@code mensagem} para o usuário (critério C3 do barema)
 * e pode usar {@code erros} para mostrar o problema de cada campo.</p>
 *
 * @param status   código HTTP (400, 404, 409, 500...)
 * @param mensagem explicação em português, sem detalhes técnicos
 * @param erros    lista de problemas por campo; vazia quando não se aplica
 */
public record ErroResposta(int status, String mensagem, List<String> erros) {
}
