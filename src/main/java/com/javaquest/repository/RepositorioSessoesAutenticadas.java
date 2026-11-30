package com.javaquest.repository;

import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Repositório responsável por consultar e registrar sessões JWT explicitamente encerradas
 * no logout ({@code javaquest.sessoes_encerradas}), impedindo reutilização de tokens revogados.
 */
@Repository
public class RepositorioSessoesAutenticadas {

    private final NamedParameterJdbcTemplate consultas;
    private final ExecutorComandoBancoJogador executor;

    /**
     * Inicializa o repositório de sessões encerradas.
     *
     * @param consultas template JDBC com parâmetros nomeados
     * @param executor executor transacional com aplicação de RLS
     */
    public RepositorioSessoesAutenticadas(NamedParameterJdbcTemplate consultas, ExecutorComandoBancoJogador executor) {
        this.consultas = consultas;
        this.executor = executor;
    }

    /**
     * Verifica se uma sessão JWT já foi marcada como encerrada pelo jogador.
     *
     * @param jogador UUID do jogador proprietário da sessão
     * @param sessao UUID da sessão ({@code session_id}) extraído do JWT
     * @return {@code true} se a sessão estiver revogada no banco
     */
    public boolean sessaoEncerrada(UUID jogador, UUID sessao) {
        return executor.executarNoContextoDoJogador(jogador, () -> consultas.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM javaquest.sessoes_encerradas
                               WHERE player_id=:jogador AND session_id=:sessao)
                """, Map.of("jogador", jogador, "sessao", sessao), Boolean.class));
    }

    /**
     * Registra o encerramento definitivo de uma sessão autenticada de forma idempotente.
     *
     * @param jogador UUID do jogador autenticado
     * @param sessao UUID da sessão ({@code session_id}) a revogar
     */
    public void encerrar(UUID jogador, UUID sessao) {
        executor.executarSemRetornoNoContextoDoJogador(jogador, () -> consultas.update("""
                INSERT INTO javaquest.sessoes_encerradas (player_id, session_id)
                VALUES (:jogador, :sessao) ON CONFLICT DO NOTHING
                """, Map.of("jogador", jogador, "sessao", sessao)));
    }
}
