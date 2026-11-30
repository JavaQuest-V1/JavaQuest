package com.javaquest.dominio;

/**
 * Representa um bloco de código público enviado ao frontend para montagem por arrastar e soltar,
 * sem expor se o bloco faz parte do gabarito ou se é um distrator.
 *
 * @param codigoIdentificadorBloco código efêmero único do bloco na tentativa atual (ex.: {@code BLOCO_1})
 * @param textoCodigoBloco trecho de código Java exibido visualmente no bloco
 */
public record BlocoCodigoDisponivel(
        String codigoIdentificadorBloco,
        String textoCodigoBloco) {
}
