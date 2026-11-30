package com.javaquest.dominio;

/**
 * Modela um inimigo enfrentado pelo herói nos andares da torre do Java Quest.
 */
public class Inimigo {
    private String nome;

    /**
     * Construtor padrão sem argumentos.
     */
    public Inimigo() {
    }

    /**
     * Cria um inimigo com o nome informado.
     *
     * @param nome nome exibível do inimigo
     */
    public Inimigo(String nome) {
        this.nome = nome;
    }

    /**
     * Executa o comportamento de contra-ataque do inimigo quando o jogador erra uma submissão.
     */
    public void contraatacar() {
        // Executa contra-ataque do inimigo
    }

    /**
     * Retorna o nome do inimigo.
     *
     * @return nome do inimigo
     */
    public String getNome() {
        return nome;
    }

    /**
     * Define o nome do inimigo.
     *
     * @param nome nome do inimigo
     */
    public void setNome(String nome) {
        this.nome = nome;
    }
}