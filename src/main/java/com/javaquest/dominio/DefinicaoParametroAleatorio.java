package com.javaquest.dominio;

import java.util.List;

/**
 * Define um parâmetro variável sorteado de forma determinística a partir do {@code attempt_id}
 * para variar valores literais e condições entre tentativas (anti-memorização).
 *
 * @param nomeMarcadorParametro nome do marcador substituído no enunciado, código e gabarito
 * @param valoresPossiveisParaSorteio lista de valores candidatos para sorteio
 */
public record DefinicaoParametroAleatorio(
        String nomeMarcadorParametro,
        List<String> valoresPossiveisParaSorteio) {
}
