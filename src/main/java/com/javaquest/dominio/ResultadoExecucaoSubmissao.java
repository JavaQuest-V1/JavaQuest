package com.javaquest.dominio;

/**
 * Enumeração dos três desfechos possíveis aceitos pela tabela {@code javaquest.submissions} no banco Supabase.
 */
public enum ResultadoExecucaoSubmissao {
    /** Resposta correta que atende integralmente ao objetivo do andar ({@code CORRECT}). */
    CORRETA("CORRECT"),
    /** Resposta incorreta que consome 1 vida e habilita dica pedagógica ({@code INCORRECT}). */
    INCORRETA("INCORRECT"),
    /** Falha técnica interna no validador que nunca penaliza o jogador ({@code TECHNICAL_ERROR}). */
    ERRO_TECNICO("TECHNICAL_ERROR");

    private final String codigoPersistidoNoBanco;

    ResultadoExecucaoSubmissao(String codigoPersistidoNoBanco) {
        this.codigoPersistidoNoBanco = codigoPersistidoNoBanco;
    }

    /**
     * Retorna o código textual exato persistido na coluna {@code result} do banco de dados.
     *
     * @return código persistido ({@code CORRECT}, {@code INCORRECT} ou {@code TECHNICAL_ERROR})
     */
    public String getCodigoPersistidoNoBanco() {
        return codigoPersistidoNoBanco;
    }
}
