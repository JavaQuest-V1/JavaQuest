package com.javaquest.repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Repositório JDBC que integra as funções SQL de sessão de estudo e as views consolidadas
 * de métricas ({@code javaquest.player_metrics}) e histórico ({@code javaquest.run_history}) no Supabase.
 */
@Repository
public class RepositorioMetricasEstudoSupabase {

    private final NamedParameterJdbcTemplate templateJdbcNomeado;
    private final ExecutorComandoBancoJogador executorComandoBancoJogador;

    /**
     * Inicializa o repositório de métricas e sessões de estudo.
     *
     * @param templateJdbcNomeado template JDBC com parâmetros nomeados
     * @param executorComandoBancoJogador executor transacional com aplicação automática de RLS
     */
    public RepositorioMetricasEstudoSupabase(
            NamedParameterJdbcTemplate templateJdbcNomeado,
            ExecutorComandoBancoJogador executorComandoBancoJogador) {
        this.templateJdbcNomeado = Objects.requireNonNull(templateJdbcNomeado);
        this.executorComandoBancoJogador = Objects.requireNonNull(executorComandoBancoJogador);
    }

    /**
     * Abre uma nova sessão de estudo ativa ou retorna o UUID da sessão já aberta para o jogador.
     *
     * @param identificadorUnicoJogador UUID do jogador autenticado
     * @return UUID da sessão de estudo ativa
     */
    public UUID abrirOuRecuperarSessaoEstudo(UUID identificadorUnicoJogador) {
        return executorComandoBancoJogador.executarNoContextoDoJogador(identificadorUnicoJogador, () ->
                templateJdbcNomeado.queryForObject(
                        "SELECT javaquest.open_study_session()",
                        new MapSqlParameterSource(),
                        UUID.class));
    }

    /**
     * Registra um intervalo de tempo ativo de estudo via {@code javaquest.record_study_time}
     * com validação de sequência e não sobreposição no banco.
     *
     * @param identificadorUnicoJogador UUID do jogador autenticado
     * @param identificadorSessaoEstudo UUID da sessão de estudo ativa
     * @param numeroSequenciaEvento número de sequência do evento dentro da sessão
     * @param identificadorTentativaAndarOpcional UUID opcional da tentativa de andar relacionada
     * @param inicioIntervalo instante inicial do intervalo
     * @param fimIntervalo instante final do intervalo
     * @param segundosAtivosNoIntervalo total de segundos ativos contabilizados no intervalo
     */
    public void registrarIntervaloTempoEstudo(
            UUID identificadorUnicoJogador,
            UUID identificadorSessaoEstudo,
            long numeroSequenciaEvento,
            UUID identificadorTentativaAndarOpcional,
            OffsetDateTime inicioIntervalo,
            OffsetDateTime fimIntervalo,
            int segundosAtivosNoIntervalo) {
        executorComandoBancoJogador.executarSemRetornoNoContextoDoJogador(identificadorUnicoJogador, () -> {
            String consultaSql = """
                    SELECT javaquest.record_study_time(
                        :identificadorSessao,
                        :numeroSequencia,
                        :identificadorTentativa,
                        :inicioIntervalo,
                        :fimIntervalo,
                        :segundosAtivos
                    )
                    """;
            MapSqlParameterSource parametros = new MapSqlParameterSource()
                    .addValue("identificadorSessao", identificadorSessaoEstudo)
                    .addValue("numeroSequencia", numeroSequenciaEvento)
                    .addValue("identificadorTentativa", identificadorTentativaAndarOpcional)
                    .addValue("inicioIntervalo", inicioIntervalo)
                    .addValue("fimIntervalo", fimIntervalo)
                    .addValue("segundosAtivos", segundosAtivosNoIntervalo);

            templateJdbcNomeado.queryForObject(consultaSql, parametros, Object.class);
        });
    }

    /**
     * Encerra uma sessão de estudo aberta via {@code javaquest.close_study_session}.
     *
     * @param identificadorUnicoJogador UUID do jogador autenticado
     * @param identificadorSessaoEstudo UUID da sessão de estudo a encerrar
     */
    public void encerrarSessaoEstudo(UUID identificadorUnicoJogador, UUID identificadorSessaoEstudo) {
        executorComandoBancoJogador.executarSemRetornoNoContextoDoJogador(identificadorUnicoJogador, () -> {
            MapSqlParameterSource parametros = new MapSqlParameterSource()
                    .addValue("identificadorSessao", identificadorSessaoEstudo);
            templateJdbcNomeado.queryForObject(
                    "SELECT javaquest.close_study_session(:identificadorSessao)",
                    parametros,
                    Object.class);
        });
    }

    /**
     * Consulta a view {@code javaquest.player_metrics} sob RLS ({@code security_invoker=true})
     * com cálculo oficial de ofensiva (streak) no fuso {@code America/Sao_Paulo}.
     *
     * @param identificadorUnicoJogador UUID do jogador autenticado
     * @return {@link Optional} com as métricas consolidadas do jogador
     */
    public Optional<RegistroMetricasConsolidadasJogador> buscarMetricasConsolidadas(UUID identificadorUnicoJogador) {
        return executorComandoBancoJogador.executarNoContextoDoJogador(identificadorUnicoJogador, () -> {
            String consultaSql = """
                    SELECT player_id, total_wins, distinct_floors, active_seconds, longest_streak, current_streak
                    FROM javaquest.player_metrics
                    WHERE player_id = :identificadorJogador
                    """;
            MapSqlParameterSource parametros = new MapSqlParameterSource()
                    .addValue("identificadorJogador", identificadorUnicoJogador);

            List<RegistroMetricasConsolidadasJogador> resultados = templateJdbcNomeado.query(
                    consultaSql,
                    parametros,
                    (rs, numeroLinha) -> new RegistroMetricasConsolidadasJogador(
                            rs.getObject("player_id", UUID.class),
                            rs.getLong("total_wins"),
                            rs.getLong("distinct_floors"),
                            rs.getLong("active_seconds"),
                            rs.getLong("longest_streak"),
                            rs.getLong("current_streak")));
            return resultados.stream().findFirst();
        });
    }

    /**
     * Lista o histórico de tentativas de ciclo do jogador ordenado da mais recente para a mais antiga.
     *
     * @param identificadorUnicoJogador UUID do jogador autenticado
     * @return lista de registros históricos de runs na view {@code javaquest.run_history}
     */
    public List<RegistroHistoricoCicloBanco> listarHistoricoCiclos(UUID identificadorUnicoJogador) {
        return executorComandoBancoJogador.executarNoContextoDoJogador(identificadorUnicoJogador, () -> {
            String consultaSql = """
                    SELECT id, cycle_number, weapon_id, status, current_floor,
                           lives_remaining, hints_remaining, started_at, ended_at, wins, active_seconds
                    FROM javaquest.run_history
                    WHERE player_id = :identificadorJogador
                    ORDER BY started_at DESC
                    """;
            MapSqlParameterSource parametros = new MapSqlParameterSource()
                    .addValue("identificadorJogador", identificadorUnicoJogador);

            return templateJdbcNomeado.query(
                    consultaSql,
                    parametros,
                    (rs, numeroLinha) -> new RegistroHistoricoCicloBanco(
                            rs.getObject("id", UUID.class),
                            rs.getInt("cycle_number"),
                            rs.getString("weapon_id"),
                            rs.getString("status"),
                            rs.getInt("current_floor"),
                            rs.getInt("lives_remaining"),
                            rs.getInt("hints_remaining"),
                            rs.getObject("started_at", OffsetDateTime.class),
                            rs.getObject("ended_at", OffsetDateTime.class),
                            rs.getLong("wins"),
                            rs.getLong("active_seconds")));
        });
    }

    /**
     * Métricas agregadas de desempenho e estudo de um jogador.
     *
     * @param identificadorUnicoJogador UUID do jogador
     * @param totalVitoriasAndares quantidade total de andares vencidos
     * @param totalAndaresDistintosVencidos quantidade de andares distintos superados
     * @param totalSegundosAtivosEstudo total acumulado de segundos ativos de estudo
     * @param maiorSequenciaDiasAtivos maior sequência histórica de dias consecutivos ativos
     * @param sequenciaAtualDiasAtivos sequência atual de dias consecutivos ativos
     */
    public record RegistroMetricasConsolidadasJogador(
            UUID identificadorUnicoJogador,
            long totalVitoriasAndares,
            long totalAndaresDistintosVencidos,
            long totalSegundosAtivosEstudo,
            long maiorSequenciaDiasAtivos,
            long sequenciaAtualDiasAtivos) {
    }

    /**
     * Registro histórico consolidado de uma tentativa de ciclo.
     *
     * @param identificadorTentativaCiclo UUID da run
     * @param numeroCiclo número do ciclo jogado
     * @param codigoArmamento código do armamento usado na run
     * @param statusTentativaCiclo status final ou atual da run
     * @param andarAlcancado último andar alcançado na run
     * @param vidasRestantes quantidade de vidas remanescentes
     * @param dicasRestantes quantidade de dicas remanescentes
     * @param iniciadaEm data/hora de início da run
     * @param encerradaEm data/hora de encerramento da run (nulo se ainda aberta)
     * @param quantidadeVitoriasNaRun número de andares vencidos nesta run
     * @param segundosAtivosNaRun segundos ativos contabilizados nesta run
     */
    public record RegistroHistoricoCicloBanco(
            UUID identificadorTentativaCiclo,
            int numeroCiclo,
            String codigoArmamento,
            String statusTentativaCiclo,
            int andarAlcancado,
            int vidasRestantes,
            int dicasRestantes,
            OffsetDateTime iniciadaEm,
            OffsetDateTime encerradaEm,
            long quantidadeVitoriasNaRun,
            long segundosAtivosNaRun) {
    }
}
