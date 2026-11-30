package com.javaquest.dominio;

import java.util.List;

/**
 * Retorno detalhado produzido pelo validador de blocos Java para alimentar o motor de combate
 * e o registro atômico no banco de dados.
 *
 * @param resultadoExecucao resultado da validação ({@code CORRETA}, {@code INCORRETA} ou {@code ERRO_TECNICO})
 * @param categoriaErroDetectada categoria pedagógica do erro quando incorreta (ou {@code null})
 * @param identificadorLacunaComErro identificador da primeira lacuna divergente encontrada (ou {@code null})
 * @param codigoJavaMontadoFinal código Java resultante após substituição dos blocos escolhidos
 * @param acoesHeroiNaArena lista de ações visuais do herói na arena (vazia em caso de erro)
 * @param tempoExecucaoEmMilissegundos duração da validação em milissegundos
 * @param versaoValidadorBlocos versão do validador utilizada no processamento
 * @param mensagemFeedbackPedagogico mensagem pedagógica explicativa destinada ao jogador
 */
public record ResultadoValidacaoBlocosJava(
        ResultadoExecucaoSubmissao resultadoExecucao,
        CategoriaErro categoriaErroDetectada,
        String identificadorLacunaComErro,
        String codigoJavaMontadoFinal,
        List<AcaoHeroi> acoesHeroiNaArena,
        long tempoExecucaoEmMilissegundos,
        String versaoValidadorBlocos,
        String mensagemFeedbackPedagogico) {

    /**
     * Indica se a submissão avaliada foi aprovada como correta.
     *
     * @return {@code true} quando {@code resultadoExecucao} for {@link ResultadoExecucaoSubmissao#CORRETA}
     */
    public boolean submissaoFoiAprovada() {
        return resultadoExecucao == ResultadoExecucaoSubmissao.CORRETA;
    }
}
