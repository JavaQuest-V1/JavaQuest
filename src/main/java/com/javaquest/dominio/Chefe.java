package com.javaquest.dominio;

/**
 * Especialização de {@link Inimigo} que representa o chefe final de um ciclo da torre (andares múltiplos de 10).
 */
public class Chefe extends Inimigo {

    /**
     * Construtor padrão sem argumentos.
     */
    public Chefe() {
    }

    /**
     * Cria um chefe com o nome especificado.
     *
     * @param nome nome do chefe de ciclo
     */
    public Chefe(String nome) {
        super(nome);
    }
}