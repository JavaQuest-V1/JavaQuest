package com.javaquest.dominio;

import java.util.List;
import java.util.UUID;

/**
 * Payload público e seguro enviado ao frontend quando um andar é iniciado, contendo enunciado,
 * template com lacunas e blocos embaralhados sem expor o gabarito nem identificar distratores.
 *
 * @param identificadorTentativaAndar UUID da tentativa de andar ativa
 * @param identificadorDesafioNoBanco identificador numérico do desafio sorteado
 * @param numeroAndarNaTorre número do andar na torre
 * @param chaveVarianteNoAndar chave textual da variante sorteada
 * @param tituloTemaPedagogico título do tema Java trabalhado no andar
 * @param enunciadoDesafioResolvido enunciado com parâmetros aleatórios já substituídos
 * @param templateCodigoComLacunasResolvido template Java com parâmetros resolvidos e marcadores de lacuna
 * @param identificadoresLacunasOrdenados lista ordenada das lacunas a preencher
 * @param blocosDisponiveisEmbaralhados pool embaralhado de blocos arrastáveis para a arena
 */
public record InstanciaDesafioBlocosPublica(
        UUID identificadorTentativaAndar,
        Long identificadorDesafioNoBanco,
        int numeroAndarNaTorre,
        String chaveVarianteNoAndar,
        String tituloTemaPedagogico,
        String enunciadoDesafioResolvido,
        String templateCodigoComLacunasResolvido,
        List<String> identificadoresLacunasOrdenados,
        List<BlocoCodigoDisponivel> blocosDisponiveisEmbaralhados) {
}
