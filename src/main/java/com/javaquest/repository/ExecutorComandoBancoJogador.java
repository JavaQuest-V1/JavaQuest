package com.javaquest.repository;

import com.javaquest.dominio.ResultadoValidacaoBlocosJava;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Porta única de acesso transacional ao banco Supabase que aplica automaticamente
 * o contexto de Row-Level Security ({@code javaquest.player_id}) por jogador em cada transação.
 */
@Component
public class ExecutorComandoBancoJogador {

    private static final String SQL_DEFINIR_CONTEXTO_JOGADOR =
            "SELECT set_config('javaquest.player_id', :identificadorJogador, true)";

    private static final String SQL_EXECUTAR_COMANDO_IDEMPOTENTE =
            "SELECT javaquest.command(CAST(:chaveIdempotencia AS uuid), :nomeOperacao, CAST(:payloadJson AS jsonb))::text";

    private final NamedParameterJdbcTemplate templateJdbcNomeado;
    private final TransactionTemplate modeloTransacaoBanco;
    private final ObjectMapper conversorJsonJackson;

    /**
     * Inicializa o executor de comandos transacionais com JDBC nomeado, gerenciador de transação e Jackson.
     *
     * @param templateJdbcNomeado template JDBC com parâmetros nomeados
     * @param modeloTransacaoBanco template programático de transações Spring
     * @param conversorJsonJackson serializador/desserializador JSON Jackson
     */
    public ExecutorComandoBancoJogador(
            NamedParameterJdbcTemplate templateJdbcNomeado,
            TransactionTemplate modeloTransacaoBanco,
            ObjectMapper conversorJsonJackson) {
        this.templateJdbcNomeado = Objects.requireNonNull(templateJdbcNomeado);
        this.modeloTransacaoBanco = Objects.requireNonNull(modeloTransacaoBanco);
        this.conversorJsonJackson = Objects.requireNonNull(conversorJsonJackson);
    }

    /**
     * Executa um comando mutável idempotente via função {@code javaquest.command} no Supabase
     * (como {@code register}, {@code onboarding}, {@code prepare}, {@code weapon}, {@code start_floor},
     * {@code submit}, {@code hint} e {@code abandon}) sob o contexto RLS do jogador.
     *
     * @param identificadorUnicoJogador UUID do jogador autenticado para isolamento RLS
     * @param chaveIdempotenciaRequisicao chave UUID de idempotência da requisição
     * @param nomeOperacaoBanco nome da operação suportada por {@code javaquest.command}
     * @param payloadOperacao mapa de parâmetros enviados como JSONB para o banco
     * @return nó JSON ({@link JsonNode}) devolvido pela função PL/pgSQL
     */
    public JsonNode executarComandoIdempotente(
            UUID identificadorUnicoJogador,
            UUID chaveIdempotenciaRequisicao,
            String nomeOperacaoBanco,
            Map<String, Object> payloadOperacao) {
        Objects.requireNonNull(identificadorUnicoJogador, "O id do jogador eh obrigatorio pro RLS.");
        Objects.requireNonNull(chaveIdempotenciaRequisicao, "A chave de idempotencia (request_id) eh obrigatoria.");
        if (nomeOperacaoBanco == null || nomeOperacaoBanco.isBlank()) {
            throw new IllegalArgumentException("O nome da operacao do banco eh obrigatorio.");
        }

        Map<String, Object> payloadSeguro = payloadOperacao != null ? payloadOperacao : Collections.emptyMap();
        String payloadSerializadoJson = conversorJsonJackson.writeValueAsString(payloadSeguro);

        return executarNoContextoDoJogador(identificadorUnicoJogador, () -> {
            MapSqlParameterSource parametrosComando = new MapSqlParameterSource()
                    .addValue("chaveIdempotencia", chaveIdempotenciaRequisicao.toString())
                    .addValue("nomeOperacao", nomeOperacaoBanco)
                    .addValue("payloadJson", payloadSerializadoJson);

            String respostaBrutaJson = templateJdbcNomeado.queryForObject(
                    SQL_EXECUTAR_COMANDO_IDEMPOTENTE,
                    parametrosComando,
                    String.class);

            if (respostaBrutaJson == null || respostaBrutaJson.isBlank()) {
                throw new IllegalStateException("O comando " + nomeOperacaoBanco + " retornou resposta vazia.");
            }
            return conversorJsonJackson.readTree(respostaBrutaJson);
        });
    }

    /**
     * Executa uma operação transacional definindo {@code javaquest.player_id} apenas para a transação atual,
     * garantindo isolamento RLS e evitando vazamento de contexto no pool de conexões HikariCP.
     *
     * @param <T> tipo do valor retornado pela operação transacional
     * @param identificadorUnicoJogador UUID do jogador autenticado
     * @param acaoProtegidaNoBanco função executada dentro da transação protegida
     * @return resultado devolvido pela ação transacional
     */
    public <T> T executarNoContextoDoJogador(
            UUID identificadorUnicoJogador,
            Supplier<T> acaoProtegidaNoBanco) {
        Objects.requireNonNull(identificadorUnicoJogador, "O id do jogador eh obrigatorio pro contexto RLS.");
        Objects.requireNonNull(acaoProtegidaNoBanco, "A acao transacional eh obrigatoria.");

        return modeloTransacaoBanco.execute(statusTransacao -> {
            aplicarContextoJogadorNaTransacaoAtual(identificadorUnicoJogador);
            return acaoProtegidaNoBanco.get();
        });
    }

    /**
     * Executa uma ação transacional sem valor de retorno sob o contexto RLS do jogador.
     *
     * @param identificadorUnicoJogador UUID do jogador autenticado
     * @param acaoProtegidaNoBanco procedimento executado dentro da transação protegida
     */
    public void executarSemRetornoNoContextoDoJogador(
            UUID identificadorUnicoJogador,
            Runnable acaoProtegidaNoBanco) {
        executarNoContextoDoJogador(identificadorUnicoJogador, () -> {
            acaoProtegidaNoBanco.run();
            return null;
        });
    }

    /**
     * Desserializa o bloco {@code validation} retornado pelo comando de submissão do banco.
     *
     * @param resposta nó JSON completo devolvido por {@code javaquest.command('submit')}
     * @return instância confirmada de {@link ResultadoValidacaoBlocosJava}
     */
    public ResultadoValidacaoBlocosJava lerValidacaoConfirmada(JsonNode resposta) {
        return conversorJsonJackson.treeToValue(resposta.required("validation"),
                ResultadoValidacaoBlocosJava.class);
    }

    private void aplicarContextoJogadorNaTransacaoAtual(UUID identificadorUnicoJogador) {
        MapSqlParameterSource parametroContexto = new MapSqlParameterSource()
                .addValue("identificadorJogador", identificadorUnicoJogador.toString());
        templateJdbcNomeado.queryForObject(SQL_DEFINIR_CONTEXTO_JOGADOR, parametroContexto, String.class);
    }
}
