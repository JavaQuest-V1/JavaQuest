package com.javaquest.dominio;

/**
 * Representa um marco de checkpoint permanente desbloqueado pelo jogador na torre (andares 1, 11, 21, 31...).
 */
public class CheckpointDesbloqueado {
    private Integer numeroAndar;

    /**
     * Construtor padrão sem argumentos.
     */
    public CheckpointDesbloqueado() {
    }

    /**
     * Cria um checkpoint desbloqueado para o número de andar informado.
     *
     * @param numeroAndar número do andar de checkpoint
     */
    public CheckpointDesbloqueado(Integer numeroAndar) {
        this.numeroAndar = numeroAndar;
    }

    /**
     * Retorna o número do andar correspondente a este checkpoint.
     *
     * @return número do andar de checkpoint
     */
    public Integer getNumeroAndar() {
        return numeroAndar;
    }

    /**
     * Define o número do andar correspondente a este checkpoint.
     *
     * @param numeroAndar número do andar de checkpoint
     */
    public void setNumeroAndar(Integer numeroAndar) {
        this.numeroAndar = numeroAndar;
    }
}