package com.javaquest.dominio;

/**
 * Definição interna de um bloco de código pertencente a uma variante de desafio,
 * mantida exclusivamente no backend para evitar vazamento do gabarito.
 *
 * @param textoCodigoComMarcadores código do bloco podendo conter marcadores de parâmetros aleatórios
 * @param blocoEhRespostaCorreta indica se o bloco integra a solução esperada
 * @param categoriaErroSeEscolhidoErrado categoria pedagógica de erro quando um distrator é escolhido
 */
public record DefinicaoBlocoVariante(
        String textoCodigoComMarcadores,
        boolean blocoEhRespostaCorreta,
        CategoriaErro categoriaErroSeEscolhidoErrado) {

    /**
     * Cria uma definição de bloco pertencente à solução correta da variante.
     *
     * @param textoCodigoComMarcadores texto do bloco com eventuais marcadores de parâmetro
     * @return instância configurada como bloco correto
     */
    public static DefinicaoBlocoVariante criarBlocoCorreto(String textoCodigoComMarcadores) {
        return new DefinicaoBlocoVariante(textoCodigoComMarcadores, true, null);
    }

    /**
     * Cria uma definição de bloco distrator associado a uma categoria específica de erro.
     *
     * @param textoCodigoComMarcadores texto do bloco distrator
     * @param categoriaErroSeEscolhidoErrado categoria pedagógica atribuída caso o jogador selecione este bloco
     * @return instância configurada como bloco distrator
     */
    public static DefinicaoBlocoVariante criarBlocoDistrator(
            String textoCodigoComMarcadores,
            CategoriaErro categoriaErroSeEscolhidoErrado) {
        return new DefinicaoBlocoVariante(textoCodigoComMarcadores, false, categoriaErroSeEscolhidoErrado);
    }
}
