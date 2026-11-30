package com.javaquest.dominio;

/**
 * Classe base abstrata que modela o armamento equipado pelo herói (Espada ou Cajado),
 * encapsulando tipo de dano, alcance, modelo visual e animação de ataque.
 */
public abstract class Armamento {
    private String tipoDano;
    private Alcance alcance;
    private String modelo3D;
    private String animacaoAtaque;

    /**
     * Construtor protegido padrão para subclasses e frameworks de serialização.
     */
    protected Armamento() {
    }

    /**
     * Inicializa os atributos comuns do armamento.
     *
     * @param tipoDano descrição ou código do tipo de dano infligido
     * @param alcance alcance de ataque do armamento
     * @param modelo3D identificador do recurso visual do armamento
     * @param animacaoAtaque identificador da animação disparada no ataque
     */
    protected Armamento(String tipoDano, Alcance alcance, String modelo3D, String animacaoAtaque) {
        this.tipoDano = tipoDano;
        this.alcance = alcance;
        this.modelo3D = modelo3D;
        this.animacaoAtaque = animacaoAtaque;
    }

    /**
     * Executa o ataque característico do armamento contra o inimigo alvo.
     *
     * @param alvo inimigo que receberá o ataque
     */
    public abstract void atacar(Inimigo alvo);

    /**
     * Retorna o tipo de dano do armamento.
     *
     * @return tipo de dano configurado
     */
    public String getTipoDano() {
        return tipoDano;
    }

    /**
     * Define o tipo de dano do armamento.
     *
     * @param tipoDano tipo de dano a configurar
     */
    public void setTipoDano(String tipoDano) {
        this.tipoDano = tipoDano;
    }

    /**
     * Retorna o alcance de ataque do armamento.
     *
     * @return alcance do armamento
     */
    public Alcance getAlcance() {
        return alcance;
    }

    /**
     * Define o alcance de ataque do armamento.
     *
     * @param alcance novo alcance do armamento
     */
    public void setAlcance(Alcance alcance) {
        this.alcance = alcance;
    }

    /**
     * Retorna o identificador do modelo visual do armamento.
     *
     * @return nome ou caminho do recurso visual
     */
    public String getModelo3D() {
        return modelo3D;
    }

    /**
     * Define o identificador do modelo visual do armamento.
     *
     * @param modelo3D nome ou caminho do recurso visual
     */
    public void setModelo3D(String modelo3D) {
        this.modelo3D = modelo3D;
    }

    /**
     * Retorna o identificador da animação de ataque do armamento.
     *
     * @return identificador da animação de ataque
     */
    public String getAnimacaoAtaque() {
        return animacaoAtaque;
    }

    /**
     * Define o identificador da animação de ataque do armamento.
     *
     * @param animacaoAtaque identificador da animação de ataque
     */
    public void setAnimacaoAtaque(String animacaoAtaque) {
        this.animacaoAtaque = animacaoAtaque;
    }
}