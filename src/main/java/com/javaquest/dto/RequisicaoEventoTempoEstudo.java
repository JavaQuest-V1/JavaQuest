package com.javaquest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO de requisição para registro de intervalo de tempo ativo consolidado pelo cronômetro
 * do cliente (com pausa automática após 300 segundos sem interação).
 *
 * @param numeroSequenciaEvento número sequencial monotônico do evento dentro da sessão de estudo
 * @param identificadorTentativaAndar UUID opcional da tentativa de andar associada ao intervalo
 * @param inicioIntervalo data e hora de início do intervalo medido
 * @param fimIntervalo data e hora de término do intervalo medido
 * @param segundosAtivosNoIntervalo quantidade de segundos efetivamente ativos contabilizados no intervalo
 */
public record RequisicaoEventoTempoEstudo(
        @Min(value = 0, message = "Numero de sequencia do evento nao pode ser negativo.")
        long numeroSequenciaEvento,

        UUID identificadorTentativaAndar,

        @NotNull(message = "Inicio do intervalo eh obrigatorio.")
        OffsetDateTime inicioIntervalo,

        @NotNull(message = "Fim do intervalo eh obrigatorio.")
        OffsetDateTime fimIntervalo,

        @Min(value = 0, message = "Segundos ativos nao podem ser negativos.")
        int segundosAtivosNoIntervalo) {
}
