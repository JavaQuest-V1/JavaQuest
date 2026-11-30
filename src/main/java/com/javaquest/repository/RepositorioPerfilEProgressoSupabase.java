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
 * Repositório JDBC responsável pelas consultas e atualizações de perfil, progressão de ciclos,
 * tentativas de ciclo ({@code cycle_runs}) e tentativas de andar ({@code floor_attempts})
 * sempre sob o contexto RLS do jogador autenticado.
 */
@Repository
public class RepositorioPerfilEProgressoSupabase {

    private final NamedParameterJdbcTemplate templateJdbcNomeado;
    private final ExecutorComandoBancoJogador executorComandoBancoJogador;

    /**
     * Inicializa o repositório de perfil e progresso do jogador.
     *
     * @param templateJdbcNomeado template JDBC com parâmetros nomeados
     * @param executorComandoBancoJogador executor transacional com aplicação automática de RLS
     */
    public RepositorioPerfilEProgressoSupabase(
            NamedParameterJdbcTemplate templateJdbcNomeado,
            ExecutorComandoBancoJogador executorComandoBancoJogador) {
        this.templateJdbcNomeado = Objects.requireNonNull(templateJdbcNomeado);
        this.executorComandoBancoJogador = Objects.requireNonNull(executorComandoBancoJogador);
    }

    /**
     * Busca os dados de perfil e o maior ciclo desbloqueado de um jogador.
     *
     * @param identificadorUnicoJogador UUID do jogador autenticado
     * @return {@link Optional} contendo o perfil com progresso, se inicializado
     */
    public Optional<RegistroPerfilComProgresso> buscarPerfilComProgresso(UUID identificadorUnicoJogador) {
        return executorComandoBancoJogador.executarNoContextoDoJogador(identificadorUnicoJogador, () -> {
            String consultaSql = """
                    SELECT p.id, p.nickname, p.programming_experience, p.acquisition_channel,
                           p.skin_id, p.preferred_weapon_id, p.onboarding_completed_at,
                           pp.highest_unlocked_cycle
                    FROM javaquest.players p
                    JOIN javaquest.player_progress pp ON pp.player_id = p.id
                    WHERE p.id = :identificadorJogador
                    """;
            MapSqlParameterSource parametros = new MapSqlParameterSource()
                    .addValue("identificadorJogador", identificadorUnicoJogador);

            List<RegistroPerfilComProgresso> resultados = templateJdbcNomeado.query(
                    consultaSql,
                    parametros,
                    (rs, numeroLinha) -> new RegistroPerfilComProgresso(
                            rs.getObject("id", UUID.class),
                            rs.getString("nickname"),
                            rs.getString("programming_experience"),
                            rs.getString("acquisition_channel"),
                            rs.getString("skin_id"),
                            rs.getString("preferred_weapon_id"),
                            rs.getObject("onboarding_completed_at", OffsetDateTime.class),
                            rs.getInt("highest_unlocked_cycle")));
            return resultados.stream().findFirst();
        });
    }

    /**
     * Busca a tentativa de ciclo atualmente aberta ({@code PREPARING} ou {@code ACTIVE}) do jogador.
     *
     * @param identificadorUnicoJogador UUID do jogador autenticado
     * @return {@link Optional} com a tentativa de ciclo aberta, se houver
     */
    public Optional<RegistroTentativaCiclo> buscarTentativaCicloAberta(UUID identificadorUnicoJogador) {
        return executorComandoBancoJogador.executarNoContextoDoJogador(identificadorUnicoJogador, () -> {
            String consultaSql = """
                    SELECT id, player_id, cycle_number, weapon_id, status,
                           current_floor, lives_remaining, hints_remaining, started_at, ended_at
                    FROM javaquest.cycle_runs
                    WHERE player_id = :identificadorJogador
                      AND status IN ('PREPARING', 'ACTIVE')
                    LIMIT 1
                    """;
            MapSqlParameterSource parametros = new MapSqlParameterSource()
                    .addValue("identificadorJogador", identificadorUnicoJogador);

            List<RegistroTentativaCiclo> resultados = templateJdbcNomeado.query(
                    consultaSql,
                    parametros,
                    (rs, numeroLinha) -> new RegistroTentativaCiclo(
                            rs.getObject("id", UUID.class),
                            rs.getObject("player_id", UUID.class),
                            rs.getInt("cycle_number"),
                            rs.getString("weapon_id"),
                            rs.getString("status"),
                            rs.getInt("current_floor"),
                            rs.getInt("lives_remaining"),
                            rs.getInt("hints_remaining"),
                            rs.getObject("started_at", OffsetDateTime.class),
                            rs.getObject("ended_at", OffsetDateTime.class)));
            return resultados.stream().findFirst();
        });
    }

    /**
     * Busca uma tentativa de ciclo específica pertencente ao jogador autenticado.
     *
     * @param identificadorUnicoJogador UUID do jogador autenticado
     * @param identificadorTentativaCiclo UUID da tentativa de ciclo desejada
     * @return {@link Optional} com o registro encontrado
     */
    public Optional<RegistroTentativaCiclo> buscarTentativaCicloPorId(
            UUID identificadorUnicoJogador,
            UUID identificadorTentativaCiclo) {
        return executorComandoBancoJogador.executarNoContextoDoJogador(identificadorUnicoJogador, () -> {
            String consultaSql = """
                    SELECT id, player_id, cycle_number, weapon_id, status,
                           current_floor, lives_remaining, hints_remaining, started_at, ended_at
                    FROM javaquest.cycle_runs
                    WHERE player_id = :identificadorJogador
                      AND id = :identificadorRun
                    LIMIT 1
                    """;
            MapSqlParameterSource parametros = new MapSqlParameterSource()
                    .addValue("identificadorJogador", identificadorUnicoJogador)
                    .addValue("identificadorRun", identificadorTentativaCiclo);

            List<RegistroTentativaCiclo> resultados = templateJdbcNomeado.query(
                    consultaSql,
                    parametros,
                    (rs, numeroLinha) -> new RegistroTentativaCiclo(
                            rs.getObject("id", UUID.class),
                            rs.getObject("player_id", UUID.class),
                            rs.getInt("cycle_number"),
                            rs.getString("weapon_id"),
                            rs.getString("status"),
                            rs.getInt("current_floor"),
                            rs.getInt("lives_remaining"),
                            rs.getInt("hints_remaining"),
                            rs.getObject("started_at", OffsetDateTime.class),
                            rs.getObject("ended_at", OffsetDateTime.class)));
            return resultados.stream().findFirst();
        });
    }

    /**
     * Busca uma tentativa de andar pelo seu identificador sob contexto RLS do jogador.
     *
     * @param identificadorUnicoJogador UUID do jogador autenticado
     * @param identificadorTentativaAndar UUID da tentativa de andar
     * @return {@link Optional} com o registro da tentativa de andar
     */
    public Optional<RegistroTentativaAndar> buscarTentativaAndarPorId(
            UUID identificadorUnicoJogador,
            UUID identificadorTentativaAndar) {
        return executorComandoBancoJogador.executarNoContextoDoJogador(identificadorUnicoJogador, () -> {
            String consultaSql = """
                    SELECT id, player_id, run_id, cycle_number, floor_number, challenge_id, status, started_at, ended_at
                    FROM javaquest.floor_attempts
                    WHERE player_id = :identificadorJogador
                      AND id = :identificadorTentativa
                    LIMIT 1
                    """;
            MapSqlParameterSource parametros = new MapSqlParameterSource()
                    .addValue("identificadorJogador", identificadorUnicoJogador)
                    .addValue("identificadorTentativa", identificadorTentativaAndar);

            List<RegistroTentativaAndar> resultados = templateJdbcNomeado.query(
                    consultaSql,
                    parametros,
                    (rs, numeroLinha) -> new RegistroTentativaAndar(
                            rs.getObject("id", UUID.class),
                            rs.getObject("player_id", UUID.class),
                            rs.getObject("run_id", UUID.class),
                            rs.getInt("cycle_number"),
                            rs.getInt("floor_number"),
                            rs.getLong("challenge_id"),
                            rs.getString("status"),
                            rs.getObject("started_at", OffsetDateTime.class),
                            rs.getObject("ended_at", OffsetDateTime.class)));
            return resultados.stream().findFirst();
        });
    }

    /**
     * Busca a tentativa de andar com status {@code ACTIVE} vinculada a uma tentativa de ciclo.
     *
     * @param identificadorUnicoJogador UUID do jogador autenticado
     * @param identificadorTentativaCiclo UUID da tentativa de ciclo
     * @return {@link Optional} com a tentativa de andar ativa, se existir
     */
    public Optional<RegistroTentativaAndar> buscarTentativaAndarAtiva(
            UUID identificadorUnicoJogador,
            UUID identificadorTentativaCiclo) {
        return executorComandoBancoJogador.executarNoContextoDoJogador(identificadorUnicoJogador, () -> {
            String consultaSql = """
                    SELECT id, player_id, run_id, cycle_number, floor_number, challenge_id, status, started_at, ended_at
                    FROM javaquest.floor_attempts
                    WHERE player_id = :identificadorJogador
                      AND run_id = :identificadorRun
                      AND status = 'ACTIVE'
                    LIMIT 1
                    """;
            MapSqlParameterSource parametros = new MapSqlParameterSource()
                    .addValue("identificadorJogador", identificadorUnicoJogador)
                    .addValue("identificadorRun", identificadorTentativaCiclo);

            List<RegistroTentativaAndar> resultados = templateJdbcNomeado.query(
                    consultaSql,
                    parametros,
                    (rs, numeroLinha) -> new RegistroTentativaAndar(
                            rs.getObject("id", UUID.class),
                            rs.getObject("player_id", UUID.class),
                            rs.getObject("run_id", UUID.class),
                            rs.getInt("cycle_number"),
                            rs.getInt("floor_number"),
                            rs.getLong("challenge_id"),
                            rs.getString("status"),
                            rs.getObject("started_at", OffsetDateTime.class),
                            rs.getObject("ended_at", OffsetDateTime.class)));
            return resultados.stream().findFirst();
        });
    }

    /**
     * Atualiza o apelido do perfil do próprio jogador sob proteção RLS.
     *
     * @param identificadorUnicoJogador UUID do jogador autenticado
     * @param novoApelidoLimpo apelido já validado e normalizado
     * @return número de linhas atualizadas no banco
     */
    public int atualizarApelidoJogador(UUID identificadorUnicoJogador, String novoApelidoLimpo) {
        return executorComandoBancoJogador.executarNoContextoDoJogador(identificadorUnicoJogador, () -> {
            // atualiza soh o perfil do proprio jogador (RLS barra qualquer outro id msm se tentarem)
            String comandoSql = """
                    UPDATE javaquest.players
                    SET nickname = :novoApelido,
                        updated_at = clock_timestamp()
                    WHERE id = :identificadorJogador
                    """;
            MapSqlParameterSource parametros = new MapSqlParameterSource()
                    .addValue("novoApelido", novoApelidoLimpo)
                    .addValue("identificadorJogador", identificadorUnicoJogador);
            return templateJdbcNomeado.update(comandoSql, parametros);
        });
    }

    /**
     * Lista em ordem cronológica as chaves das variantes já enfrentadas pelo jogador em um andar específico.
     *
     * @param identificadorUnicoJogador UUID do jogador autenticado
     * @param numeroAndarNaTorre número do andar consultado
     * @return lista ordenada de {@code variant_key} já vistas pelo jogador nesse andar
     */
    public List<String> listarChavesVariantesVistasNoAndar(UUID identificadorUnicoJogador, int numeroAndarNaTorre) {
        return executorComandoBancoJogador.executarNoContextoDoJogador(identificadorUnicoJogador, () -> {
            String consultaSql = """
                    SELECT c.variant_key
                    FROM javaquest.floor_attempts a
                    JOIN javaquest.challenges c ON c.id = a.challenge_id
                    WHERE a.player_id = :identificadorJogador
                      AND a.floor_number = :numeroAndar
                    ORDER BY a.started_at ASC, a.id ASC
                    """;
            MapSqlParameterSource parametros = new MapSqlParameterSource()
                    .addValue("identificadorJogador", identificadorUnicoJogador)
                    .addValue("numeroAndar", numeroAndarNaTorre);

            return templateJdbcNomeado.queryForList(consultaSql, parametros, String.class);
        });
    }

    /**
     * Registro consolidado do perfil do jogador com seu maior ciclo desbloqueado.
     *
     * @param identificadorUnicoJogador UUID do jogador
     * @param apelidoHeroi apelido escolhido pelo jogador
     * @param nivelExperienciaBanco código do nível de experiência persistido
     * @param canalAquisicaoBanco código do canal de aquisição persistido
     * @param codigoAparencia2D código da aparência 2D associada ao herói
     * @param codigoArmamentoPreferido código do armamento preferido do jogador
     * @param dataConclusaoOnboarding data/hora de conclusão do onboarding (nulo se pendente)
     * @param maiorCicloDesbloqueado maior ciclo já desbloqueado pelo jogador
     */
    public record RegistroPerfilComProgresso(
            UUID identificadorUnicoJogador,
            String apelidoHeroi,
            String nivelExperienciaBanco,
            String canalAquisicaoBanco,
            String codigoAparencia2D,
            String codigoArmamentoPreferido,
            OffsetDateTime dataConclusaoOnboarding,
            int maiorCicloDesbloqueado) {

        /**
         * Indica se o jogador já finalizou o fluxo inicial de onboarding.
         *
         * @return {@code true} caso {@code dataConclusaoOnboarding} não seja nulo
         */
        public boolean onboardingFoiConcluido() {
            return dataConclusaoOnboarding != null;
        }

        /**
         * Calcula o número do andar correspondente ao maior checkpoint permanente desbloqueado (1, 11, 21, 31...).
         *
         * @return número do andar do maior checkpoint
         */
        public int calcularAndarMaiorCheckpoint() {
            return 10 * (maiorCicloDesbloqueado - 1) + 1;
        }
    }

    /**
     * Registro de uma tentativa de ciclo ({@code javaquest.cycle_runs}).
     *
     * @param identificadorTentativaCiclo UUID da tentativa de ciclo
     * @param identificadorUnicoJogador UUID do jogador dono da tentativa
     * @param numeroCiclo número do ciclo em execução
     * @param codigoArmamentoFixo código do armamento escolhido para a run
     * @param statusTentativaCiclo status da run ({@code PREPARING}, {@code ACTIVE}, {@code WON}, {@code DEFEATED} ou {@code ABANDONED})
     * @param numeroAndarAtual andar atual da run
     * @param quantidadeVidasRestantes saldo de vidas restantes
     * @param quantidadeDicasRestantes saldo de dicas restantes
     * @param iniciadaEm data/hora de abertura da run
     * @param encerradaEm data/hora de encerramento da run (nulo se ainda aberta)
     */
    public record RegistroTentativaCiclo(
            UUID identificadorTentativaCiclo,
            UUID identificadorUnicoJogador,
            int numeroCiclo,
            String codigoArmamentoFixo,
            String statusTentativaCiclo,
            int numeroAndarAtual,
            int quantidadeVidasRestantes,
            int quantidadeDicasRestantes,
            OffsetDateTime iniciadaEm,
            OffsetDateTime encerradaEm) {
    }

    /**
     * Registro de uma tentativa de andar ({@code javaquest.floor_attempts}).
     *
     * @param identificadorTentativaAndar UUID da tentativa de andar
     * @param identificadorUnicoJogador UUID do jogador
     * @param identificadorTentativaCiclo UUID da tentativa de ciclo pai
     * @param numeroCiclo número do ciclo
     * @param numeroAndar número do andar na torre
     * @param identificadorDesafioNoBanco identificador do desafio sorteado
     * @param statusTentativaAndar status da tentativa de andar
     * @param iniciadaEm data/hora de abertura da tentativa
     * @param encerradaEm data/hora de encerramento da tentativa (nulo se ativa)
     */
    public record RegistroTentativaAndar(
            UUID identificadorTentativaAndar,
            UUID identificadorUnicoJogador,
            UUID identificadorTentativaCiclo,
            int numeroCiclo,
            int numeroAndar,
            long identificadorDesafioNoBanco,
            String statusTentativaAndar,
            OffsetDateTime iniciadaEm,
            OffsetDateTime encerradaEm) {
    }
}
