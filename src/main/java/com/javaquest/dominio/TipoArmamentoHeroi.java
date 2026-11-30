package com.javaquest.dominio;

/**
 * Enumeração dos armamentos selecionáveis pelo herói, mapeando os nomes em português
 * para os identificadores oficiais da tabela {@code javaquest.weapons} ({@code SWORD} e {@code STAFF}).
 */
public enum TipoArmamentoHeroi {
    /** Armamento físico de curto alcance ({@code SWORD}). */
    ESPADA("SWORD"),
    /** Armamento arcano de longo alcance ({@code STAFF}). */
    CAJADO("STAFF");

    private final String codigoArmamentoBanco;

    TipoArmamentoHeroi(String codigoArmamentoBanco) {
        this.codigoArmamentoBanco = codigoArmamentoBanco;
    }

    /**
     * Retorna o código oficial do armamento na tabela {@code javaquest.weapons}.
     *
     * @return código persistido no banco ({@code SWORD} ou {@code STAFF})
     */
    public String getCodigoArmamentoBanco() {
        return codigoArmamentoBanco;
    }

    /**
     * Converte um texto em português ou inglês ({@code ESPADA}/{@code SWORD} ou {@code CAJADO}/{@code STAFF})
     * para a constante correspondente de {@link TipoArmamentoHeroi}.
     *
     * @param textoInformado identificador textual recebido da API ou interface
     * @return constante correspondente de {@link TipoArmamentoHeroi}
     * @throws IllegalArgumentException caso o texto seja vazio ou não represente um armamento válido
     */
    public static TipoArmamentoHeroi converterDeTexto(String textoInformado) {
        if (textoInformado == null || textoInformado.isBlank()) {
            throw new IllegalArgumentException("Tipo de armamento eh obrigatorio.");
        }
        String textoNormalizado = textoInformado.trim().toUpperCase();
        return switch (textoNormalizado) {
            case "ESPADA", "SWORD" -> ESPADA;
            case "CAJADO", "STAFF" -> CAJADO;
            default -> throw new IllegalArgumentException("Armamento invalido: " + textoInformado);
        };
    }
}
