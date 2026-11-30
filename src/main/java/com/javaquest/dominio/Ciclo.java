package com.javaquest.dominio;

/**
 * Representa um ciclo temático de 10 andares na torre de progressão do Java Quest.
 */
public class Ciclo {
    private Integer andarInicial;
    private Integer andarFinal;
    private boolean desbloqueado;

    /**
     * Construtor padrão sem argumentos.
     */
    public Ciclo() {
    }

    /**
     * Cria um ciclo definindo seu intervalo de andares e estado de desbloqueio.
     *
     * @param andarInicial primeiro andar (checkpoint) do ciclo
     * @param andarFinal último andar (chefe) do ciclo
     * @param desbloqueado indica se o ciclo está liberado para o jogador
     */
    public Ciclo(Integer andarInicial, Integer andarFinal, boolean desbloqueado) {
        this.andarInicial = andarInicial;
        this.andarFinal = andarFinal;
        this.desbloqueado = desbloqueado;
    }

    /**
     * Indica se este ciclo já foi desbloqueado para o jogador.
     *
     * @return {@code true} se o ciclo estiver desbloqueado
     */
    public boolean estaDesbloqueado() {
        return desbloqueado;
    }

    /**
     * Atualiza o estado de desbloqueio do ciclo.
     *
     * @param desbloqueado novo estado de desbloqueio
     */
    public void setDesbloqueado(boolean desbloqueado) {
        this.desbloqueado = desbloqueado;
    }

    /**
     * Retorna o número do andar inicial do ciclo.
     *
     * @return número do andar inicial
     */
    public Integer getAndarInicial() {
        return andarInicial;
    }

    /**
     * Define o número do andar inicial do ciclo.
     *
     * @param andarInicial número do andar inicial
     */
    public void setAndarInicial(Integer andarInicial) {
        this.andarInicial = andarInicial;
    }

    /**
     * Retorna o número do andar final (chefe) do ciclo.
     *
     * @return número do andar final
     */
    public Integer getAndarFinal() {
        return andarFinal;
    }

    /**
     * Define o número do andar final (chefe) do ciclo.
     *
     * @param andarFinal número do andar final
     */
    public void setAndarFinal(Integer andarFinal) {
        this.andarFinal = andarFinal;
    }
}