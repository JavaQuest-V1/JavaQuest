package com.javaquest.dominio;

/**
 * Enumeração dos tipos de ação animada que o herói executa na arena de combate.
 */
public enum TipoAcaoHeroi {
    /** Movimento de aproximação do herói no tabuleiro da arena. */
    MOVER,
    /** Interação do herói com elementos ou mecanismos do cenário. */
    INTERAGIR,
    /** Golpe corpo a corpo ou disparo arcano direcionado ao inimigo. */
    ATACAR
}