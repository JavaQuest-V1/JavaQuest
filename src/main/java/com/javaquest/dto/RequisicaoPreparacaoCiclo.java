package com.javaquest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO de requisição para abertura de uma nova tentativa de ciclo em estado {@code PREPARING} (RF-08, RF-11 e RF-12).
 *
 * @param numeroCiclo número do ciclo desbloqueado a ser iniciado (maior ou igual a 1)
 * @param tipoArmamento armamento inicial da tentativa ({@code ESPADA}/{@code SWORD} ou {@code CAJADO}/{@code STAFF})
 */
public record RequisicaoPreparacaoCiclo(
        @Min(value = 1, message = "Numero do ciclo precisa ser maior ou igual a 1.")
        int numeroCiclo,

        @NotBlank(message = "Armamento (ESPADA/SWORD ou CAJADO/STAFF) eh obrigatorio.")
        String tipoArmamento) {
}
