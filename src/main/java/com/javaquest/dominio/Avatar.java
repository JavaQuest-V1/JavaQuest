package com.javaquest.dominio;

import java.util.Objects;

/**
 * Representa a aparência visual associada ao herói controlado pelo jogador na arena.
 */
public class Avatar {
    private String modelo3D;

    /**
     * Construtor padrão sem argumentos.
     */
    public Avatar() {
    }

    /**
     * Cria um avatar com o identificador de modelo informado.
     *
     * @param modelo3D identificador do recurso visual do avatar
     */
    public Avatar(String modelo3D) {
        this.modelo3D = modelo3D;
    }

    /**
     * Retorna o identificador do modelo visual do avatar.
     *
     * @return identificador do modelo visual
     */
    public String getModelo3D() {
        return modelo3D;
    }

    /**
     * Define o identificador do modelo visual do avatar.
     *
     * @param modelo3D novo identificador de modelo visual
     */
    public void setModelo3D(String modelo3D) {
        this.modelo3D = modelo3D;
    }

    /**
     * Compara igualdade estrutural com base no identificador de modelo visual.
     *
     * @param o objeto a comparar
     * @return {@code true} se ambos os avatares apontarem para o mesmo modelo
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Avatar avatar)) {
            return false;
        }
        return Objects.equals(modelo3D, avatar.modelo3D);
    }

    /**
     * Calcula o código hash coerente com {@link #equals(Object)}.
     *
     * @return código hash baseado no modelo visual
     */
    @Override
    public int hashCode() {
        return Objects.hash(modelo3D);
    }
}