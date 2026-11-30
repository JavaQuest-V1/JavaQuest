package com.javaquest.dominio;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Objeto de valor imutável que representa o conjunto de blocos arrastados pelo jogador
 * para cada lacuna do desafio (substituindo entrada em texto livre).
 */
public class RespostaBlocosEnviadaJogador {

    // mapa no formato identificadorLacuna (ex: LACUNA_1) -> codigoIdentificadorBloco (ex: BLOCO_3)
    private final Map<String, String> blocosEscolhidosPorLacuna;

    /**
     * Cria uma resposta imutável a partir do mapa de blocos escolhidos por lacuna.
     *
     * @param blocosEscolhidosPorLacuna mapa associando cada identificador de lacuna ao código do bloco selecionado
     */
    public RespostaBlocosEnviadaJogador(Map<String, String> blocosEscolhidosPorLacuna) {
        if (blocosEscolhidosPorLacuna == null) {
            this.blocosEscolhidosPorLacuna = Collections.emptyMap();
        } else {
            this.blocosEscolhidosPorLacuna = Collections.unmodifiableMap(new LinkedHashMap<>(blocosEscolhidosPorLacuna));
        }
    }

    /**
     * Retorna o mapa imutável de blocos selecionados indexados pelo identificador da lacuna.
     *
     * @return mapa não modificável de escolhas por lacuna
     */
    public Map<String, String> getBlocosEscolhidosPorLacuna() {
        return blocosEscolhidosPorLacuna;
    }
}
