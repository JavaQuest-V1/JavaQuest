package com.javaquest.dominio;

/**
 * Classificação pedagógica dos erros cometidos pelo jogador ao montar blocos de código Java,
 * utilizada para selecionar dicas direcionadas e métricas de dificuldade.
 */
public enum CategoriaErro {
    /** Erro estrutural ou de escrita na sintaxe da linguagem Java. */
    SINTAXE,
    /** Erro na lógica condicional, operadores ou fluxo de controle. */
    LOGICA,
    /** Erro na escolha ou invocação de método do herói ou biblioteca padrão. */
    METODO,
    /** Erro de compatibilidade de tipo de dado ou valor literal. */
    TIPO_DE_DADO
}