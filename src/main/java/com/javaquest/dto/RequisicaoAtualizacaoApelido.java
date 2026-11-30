package com.javaquest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de requisição para atualização do apelido do herói no perfil do jogador (RF-02).
 *
 * @param novoApelidoHeroi novo apelido escolhido pelo jogador (até 30 caracteres)
 */
public record RequisicaoAtualizacaoApelido(
        @NotBlank(message = "Novo apelido do heroi eh obrigatorio.")
        @Size(max = 30, message = "Apelido do heroi deve ter no maximo 30 caracteres.")
        String novoApelidoHeroi) {
}
