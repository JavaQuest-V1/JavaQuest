package com.javaquest.dominio;

/**
 * Especialização de {@link Armamento} que representa o Cajado mágico de ataque elemental à longa distância.
 */
public class Cajado extends Armamento {

    /**
     * Cria um cajado com os atributos padrão de dano arcano e alcance longo.
     */
    public Cajado() {
        super("ELEMENTAL_ARCANO", Alcance.LONGO, "cajado_3d.glb", "ataque_cajado");
    }

    /**
     * Cria um cajado personalizando o recurso visual e o identificador de animação.
     *
     * @param modelo3D recurso visual do cajado
     * @param animacaoAtaque identificador da animação de ataque arcano
     */
    public Cajado(String modelo3D, String animacaoAtaque) {
        super("ELEMENTAL_ARCANO", Alcance.LONGO, modelo3D, animacaoAtaque);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void atacar(Inimigo alvo) {
        if (alvo != null) {
            // Execução de ataque mágico de longa distância
        }
    }
}