package com.javaquest.excecao;

/**
 * Exceção lançada quando um jogador excede o limite de taxa de requisições por minuto
 * em operações de submissão de código ou solicitação de dicas (RNF-14, mapeada para HTTP 429).
 */
public class ExcecaoLimiteTaxaExcedido extends RuntimeException {

    /**
     * Tempo mínimo em segundos que o cliente deve aguardar antes de repetir a requisição.
     */
    private final long segundosParaTentarNovamente;

    /**
     * Cria uma exceção de limite de taxa excedido com tempo sugerido de espera.
     *
     * @param mensagemErro mensagem descritiva do bloqueio
     * @param segundosParaTentarNovamente quantidade mínima de segundos até nova tentativa permitida
     */
    public ExcecaoLimiteTaxaExcedido(String mensagemErro, long segundosParaTentarNovamente) {
        super(mensagemErro);
        this.segundosParaTentarNovamente = Math.max(1L, segundosParaTentarNovamente);
    }

    /**
     * Retorna o tempo restante em segundos para o cabeçalho HTTP {@code Retry-After}.
     *
     * @return quantidade de segundos para tentar novamente
     */
    public long getSegundosParaTentarNovamente() {
        return segundosParaTentarNovamente;
    }
}
