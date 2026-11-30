package com.javaquest.dto;

import java.util.UUID;

/**
 * DTO opcional de requisição para logout explícito no backend com encerramento da sessão de estudo ativa.
 *
 * @param identificadorSessaoEstudo UUID opcional da sessão de estudo em aberto a ser fechada
 */
public record RequisicaoLogoutJogador(
        UUID identificadorSessaoEstudo) {
}
