package com.javaquest.dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Receita completa de uma variante de desafio em blocos mantida exclusivamente no servidor,
 * contendo enunciado, template com lacunas, gabarito, distratores, parâmetros aleatórios
 * e mapeamento de ações do herói para Espada e Cajado.
 *
 * @param identificadorDesafioNoBanco identificador único do desafio no banco/catálogo
 * @param numeroAndarNaTorre número do andar ao qual esta variante pertence
 * @param chaveVarianteNoAndar chave da variante no andar (ex.: {@code v1}, {@code v2}, {@code v3})
 * @param numeroRevisaoVariante número da revisão do desafio
 * @param tituloTemaPedagogico título do tópico pedagógico de Java trabalhado
 * @param enunciadoComMarcadores enunciado contendo marcadores de parâmetros sorteáveis
 * @param templateCodigoComLacunas template de código Java com placeholders de lacunas
 * @param lacunasObrigatorias lista ordenada de lacunas obrigatórias da variante
 * @param blocosDisponiveisNaVariante conjunto completo de blocos corretos e distratores
 * @param parametrosAleatoriosDaVariante parâmetros sorteados por tentativa
 * @param acoesHeroiComEspada sequência base de ações do herói quando equipado com Espada
 * @param acoesHeroiComCajado sequência base de ações do herói quando equipado com Cajado
 * @param varianteAtivaNoCatalogo indica se a variante está ativa para sorteio
 * @param parametroQuantidadeAtaques nome opcional de parâmetro que controla o número de repetições de ataque
 * @param parametrosAtaquesCondicionais lista opcional de parâmetros avaliados contra {@code valorMinimoAtaque}
 * @param valorMinimoAtaque limiar mínimo usado na contagem de ataques condicionais
 */
public record DefinicaoVarianteDesafioBlocos(
        Long identificadorDesafioNoBanco,
        int numeroAndarNaTorre,
        String chaveVarianteNoAndar,
        int numeroRevisaoVariante,
        String tituloTemaPedagogico,
        String enunciadoComMarcadores,
        String templateCodigoComLacunas,
        List<DefinicaoLacunaCodigo> lacunasObrigatorias,
        List<DefinicaoBlocoVariante> blocosDisponiveisNaVariante,
        List<DefinicaoParametroAleatorio> parametrosAleatoriosDaVariante,
        List<TipoAcaoHeroi> acoesHeroiComEspada,
        List<TipoAcaoHeroi> acoesHeroiComCajado,
        boolean varianteAtivaNoCatalogo,
        String parametroQuantidadeAtaques,
        List<String> parametrosAtaquesCondicionais,
        Integer valorMinimoAtaque) {

    /**
     * Resolve a sequência concreta de ações do herói na arena de acordo com o armamento equipado
     * e os valores de parâmetros sorteados na tentativa atual.
     *
     * @param codigoArmamentoDaRun código do armamento ({@code SWORD}/{@code ESPADA} ou {@code STAFF}/{@code CAJADO})
     * @param valoresSorteados mapa de valores sorteados para os marcadores da variante
     * @return lista imutável de {@link AcaoHeroi} a reproduzir na arena
     * @throws IllegalArgumentException caso o código do armamento seja desconhecido
     */
    public List<AcaoHeroi> resolverAcoesHeroiParaArmamento(
            String codigoArmamentoDaRun, Map<String, String> valoresSorteados) {
        List<TipoAcaoHeroi> tiposDeAcao = switch (codigoArmamentoDaRun) {
            case "STAFF", "CAJADO" -> acoesHeroiComCajado;
            case "SWORD", "ESPADA" -> acoesHeroiComEspada;
            default -> throw new IllegalArgumentException("Armamento desconhecido: " + codigoArmamentoDaRun);
        };
        int quantidadeAtaques = calcularQuantidadeAtaques(valoresSorteados);
        List<AcaoHeroi> acoes = new ArrayList<>();
        for (TipoAcaoHeroi tipo : tiposDeAcao) {
            int repeticoes = tipo == TipoAcaoHeroi.ATACAR ? quantidadeAtaques : 1;
            for (int indice = 0; indice < repeticoes; indice++) {
                acoes.add(new AcaoHeroi(tipo));
            }
        }
        return List.copyOf(acoes);
    }

    private int calcularQuantidadeAtaques(Map<String, String> valoresSorteados) {
        if (parametroQuantidadeAtaques != null) {
            return Integer.parseInt(valoresSorteados.get(parametroQuantidadeAtaques));
        }
        if (parametrosAtaquesCondicionais == null) {
            return 1;
        }
        return Math.toIntExact(parametrosAtaquesCondicionais.stream()
                .map(valoresSorteados::get)
                .mapToInt(Integer::parseInt)
                .filter(valor -> valor >= valorMinimoAtaque)
                .count());
    }
}
