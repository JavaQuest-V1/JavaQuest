package com.javaquest.dominio;

/**
 * Representa uma ação individual executada pelo herói na arena após validação bem-sucedida de um desafio.
 */
public class AcaoHeroi {
    private TipoAcaoHeroi tipo;

    /**
     * Construtor padrão sem argumentos para serialização/desserialização.
     */
    public AcaoHeroi() {
    }

    /**
     * Cria uma ação de herói com o tipo especificado.
     *
     * @param tipo tipo da ação visual/lógica do herói
     */
    public AcaoHeroi(TipoAcaoHeroi tipo) {
        this.tipo = tipo;
    }

    /**
     * Retorna o tipo desta ação do herói.
     *
     * @return tipo da ação configurada
     */
    public TipoAcaoHeroi getTipo() {
        return tipo;
    }

    /**
     * Define o tipo desta ação do herói.
     *
     * @param tipo tipo da ação a atribuir
     */
    public void setTipo(TipoAcaoHeroi tipo) {
        this.tipo = tipo;
    }
}