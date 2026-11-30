package com.javaquest.dominio;

/**
 * Enumeração dos canais de aquisição declarados pelo jogador durante o onboarding (RF-04).
 */
public enum CanalAquisicao {
    /** Descoberta via YouTube. */
    YOUTUBE,
    /** Descoberta via TikTok. */
    TIKTOK,
    /** Descoberta via indicação de amigos, professores ou colegas. */
    INDICACAO,
    /** Descoberta via Instagram. */
    INSTAGRAM,
    /** Outros canais não listados explicitamente. */
    OUTROS
}