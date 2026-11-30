package com.javaquest.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.Map;

/**
 * DTO de requisição contendo o mapeamento dos blocos arrastados pelo jogador
 * para cada lacuna do desafio (por exemplo, {@code LACUNA_1 -> BLOCO_3}).
 *
 * @param blocosEscolhidosPorLacuna mapa não vazio associando identificador da lacuna ao identificador do bloco selecionado
 */
public record RequisicaoSubmissaoBlocos(
        @NotEmpty(message = "Informe ao menos uma lacuna preenchida com bloco.")
        Map<String, String> blocosEscolhidosPorLacuna) {
}
