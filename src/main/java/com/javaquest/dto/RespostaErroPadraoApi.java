package com.javaquest.dto;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * DTO padronizado de resposta de erro HTTP retornado por todos os controladores REST da API.
 *
 * @param codigoStatusHttp código numérico HTTP correspondente ao erro
 * @param codigoErro código simbólico de negócio ou validação
 * @param mensagemErro descrição legível do erro para o cliente
 * @param caminhoRequisicao URI da requisição que originou o erro
 * @param instanteOcorrencia data e hora em que o erro foi registrado pelo servidor
 * @param detalhesValidacao lista opcional de detalhes por campo em falhas de validação
 */
public record RespostaErroPadraoApi(
        int codigoStatusHttp,
        String codigoErro,
        String mensagemErro,
        String caminhoRequisicao,
        OffsetDateTime instanteOcorrencia,
        List<String> detalhesValidacao) {
}
