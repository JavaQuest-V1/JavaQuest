package com.javaquest.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO de requisição para troca de armamento antes do início do primeiro andar
 * de uma run (RF-08).
 *
 * @param novoTipoArmamento novo tipo de armamento desejado
 *                          ({@code ESPADA}/{@code SWORD} ou
 *                          {@code CAJADO}/{@code STAFF})
 */
public record RequisicaoTrocaArmamentoCiclo(
                @NotBlank(message = "Novo armamento (ESPADA/SWORD ou CAJADO/STAFF) eh obrigatorio.") String novoTipoArmamento) {
}
