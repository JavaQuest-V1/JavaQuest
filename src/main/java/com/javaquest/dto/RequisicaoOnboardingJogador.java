package com.javaquest.dto;

import com.javaquest.dominio.CanalAquisicao;
import com.javaquest.dominio.NivelExperiencia;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO de requisição do wizard de onboarding do jogador (RF-02, RF-03, RF-04 e RF-07).
 *
 * @param apelidoHeroi apelido escolhido para o herói (máximo de 30 caracteres)
 * @param nivelExperiencia nível declarado de experiência prévia em Java
 * @param canalAquisicao canal pelo qual o jogador conheceu o Java Quest
 * @param tipoArmamentoInicial armamento inicial escolhido ({@code ESPADA}/{@code SWORD} ou {@code CAJADO}/{@code STAFF})
 */
public record RequisicaoOnboardingJogador(
        @NotBlank(message = "Apelido do heroi eh obrigatorio.")
        @Size(max = 30, message = "Apelido do heroi deve ter no maximo 30 caracteres.")
        String apelidoHeroi,

        @NotNull(message = "Nivel de experiencia eh obrigatorio.")
        NivelExperiencia nivelExperiencia,

        @NotNull(message = "Canal de aquisicao eh obrigatorio.")
        CanalAquisicao canalAquisicao,

        @NotBlank(message = "Armamento inicial (ESPADA/SWORD ou CAJADO/STAFF) eh obrigatorio.")
        String tipoArmamentoInicial) {
}
