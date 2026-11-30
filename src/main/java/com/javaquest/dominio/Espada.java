package com.javaquest.dominio;

/**
 * Especialização de {@link Armamento} que representa a Espada de combate físico em curto alcance.
 */
public class Espada extends Armamento {

    /**
     * Cria uma espada com os atributos padrão de dano físico e alcance curto.
     */
    public Espada() {
        super("FISICO", Alcance.CURTO, "espada_3d.glb", "ataque_espada");
    }

    /**
     * Cria uma espada personalizando o recurso visual e o identificador de animação.
     *
     * @param modelo3D recurso visual da espada
     * @param animacaoAtaque identificador da animação de golpe corpo a corpo
     */
    public Espada(String modelo3D, String animacaoAtaque) {
        super("FISICO", Alcance.CURTO, modelo3D, animacaoAtaque);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void atacar(Inimigo alvo) {
        if (alvo != null) {
            // Execução de ataque corpo a corpo de curto alcance
        }
    }
}