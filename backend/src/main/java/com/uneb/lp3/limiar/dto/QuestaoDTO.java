package com.uneb.lp3.limiar.dto;

import com.uneb.lp3.limiar.model.Questao;

/**
 * Questão do quiz como o aluno a recebe (RF06): sem a resposta correta, que nunca vai ao front.
 *
 * <p>A correção é feita no back-end. A entidade JPA não é exposta (RNF04).</p>
 *
 * @param id           id da questão, usado pelo aluno ao responder
 * @param enunciado    texto da pergunta
 * @param alternativaA texto da alternativa A
 * @param alternativaB texto da alternativa B
 * @param alternativaC texto da alternativa C
 * @param alternativaD texto da alternativa D
 */
public record QuestaoDTO(Long id, String enunciado,
        String alternativaA, String alternativaB, String alternativaC, String alternativaD) {

    /**
     * Converte a entidade em DTO, copiando só o que o aluno pode ver.
     *
     * @param questao entidade buscada no banco
     * @return DTO com id, enunciado e as quatro alternativas
     */
    public static QuestaoDTO de(Questao questao) {
        return new QuestaoDTO(questao.getId(), questao.getEnunciado(),
                questao.getAlternativaA(), questao.getAlternativaB(),
                questao.getAlternativaC(), questao.getAlternativaD());
    }
}
