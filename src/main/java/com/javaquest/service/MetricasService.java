package com.javaquest.service;

import com.javaquest.repository.RepositorioCatalogoBancoSupabase;
import com.javaquest.repository.RepositorioCatalogoBancoSupabase.RegistroAparenciaHeroi2D;
import com.javaquest.repository.RepositorioMetricasEstudoSupabase;
import com.javaquest.repository.RepositorioMetricasEstudoSupabase.RegistroHistoricoCicloBanco;
import com.javaquest.repository.RepositorioMetricasEstudoSupabase.RegistroMetricasConsolidadasJogador;
import com.javaquest.repository.RepositorioPerfilEProgressoSupabase;
import com.javaquest.repository.RepositorioPerfilEProgressoSupabase.RegistroPerfilComProgresso;
import com.javaquest.repository.RepositorioPerfilEProgressoSupabase.RegistroTentativaCiclo;
import com.javaquest.seguranca.UsuarioAutenticadoJwt;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.transaction.annotation.Transactional;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Serviço responsável pela gestão da sessão única de estudo (com pausa automática após 300 segundos
 * de inatividade), registro idempotente de intervalos de tempo ativo, cálculo oficial de ofensiva
 * em {@code America/Sao_Paulo} e consolidação do dashboard do jogador (RF-22, RF-23 e RF-24).
 */
@Service
public class MetricasService {

    /**
     * Limite de inatividade em segundos (5 minutos) após o qual o cronômetro no cliente pausa automaticamente (RF-24).
     */
    public static final int LIMITE_INATIVIDADE_SESSAO_SEGUNDOS = 300;

    private final RepositorioMetricasEstudoSupabase repositorioMetricasEstudo;
    private final RepositorioPerfilEProgressoSupabase repositorioPerfilEProgresso;
    private final RepositorioCatalogoBancoSupabase repositorioCatalogoBanco;

    /**
     * Inicializa o serviço de métricas e sessões de estudo.
     *
     * @param repositorioMetricasEstudo repositório de sessões, eventos de tempo e views de métricas
     * @param repositorioPerfilEProgresso repositório de perfil, progresso e runs abertas
     * @param repositorioCatalogoBanco repositório de aparência 2D padrão do herói
     */
    public MetricasService(
            RepositorioMetricasEstudoSupabase repositorioMetricasEstudo,
            RepositorioPerfilEProgressoSupabase repositorioPerfilEProgresso,
            RepositorioCatalogoBancoSupabase repositorioCatalogoBanco) {
        this.repositorioMetricasEstudo = Objects.requireNonNull(repositorioMetricasEstudo);
        this.repositorioPerfilEProgresso = Objects.requireNonNull(repositorioPerfilEProgresso);
        this.repositorioCatalogoBanco = Objects.requireNonNull(repositorioCatalogoBanco);
    }

    /**
     * Abre uma sessão única de estudo para o jogador ou recupera a sessão já ativa,
     * evitando duplicidade quando múltiplas abas são abertas.
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @return identificador da sessão ativa e limite de inatividade em segundos
     */
    public ResultadoAberturaSessaoEstudo abrirOuRecuperarSessaoEstudo(UsuarioAutenticadoJwt usuarioAutenticado) {
        Objects.requireNonNull(usuarioAutenticado, "O usuario autenticado eh obrigatorio.");
        UUID identificadorSessaoAtiva = repositorioMetricasEstudo
                .abrirOuRecuperarSessaoEstudo(usuarioAutenticado.identificadorUnicoJogador());
        return new ResultadoAberturaSessaoEstudo(
                identificadorSessaoAtiva,
                LIMITE_INATIVIDADE_SESSAO_SEGUNDOS);
    }

    /**
     * Valida e grava um intervalo de tempo ativo de estudo de forma idempotente por número de sequência,
     * contabilizando também tempo gasto em derrotas, abandonos e replays.
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @param dadosEventoTempo dados do intervalo cronometrado pelo cliente
     */
    public void registrarIntervaloTempoEstudo(
            UsuarioAutenticadoJwt usuarioAutenticado,
            DadosEventoTempoEstudo dadosEventoTempo) {
        Objects.requireNonNull(usuarioAutenticado, "O usuario autenticado eh obrigatorio.");
        Objects.requireNonNull(dadosEventoTempo, "O intervalo de estudo eh obrigatorio.");

        dadosEventoTempo.validar();
        repositorioMetricasEstudo.registrarIntervaloTempoEstudo(
                usuarioAutenticado.identificadorUnicoJogador(),
                dadosEventoTempo.identificadorSessaoEstudo(),
                dadosEventoTempo.numeroSequenciaEvento(),
                dadosEventoTempo.identificadorTentativaAndarOpcional(),
                dadosEventoTempo.inicioIntervalo(),
                dadosEventoTempo.fimIntervalo(),
                dadosEventoTempo.segundosAtivosNoIntervalo());
    }

    /**
     * Encerra a sessão de estudo informada sem intervalo adicional pendente.
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @param identificadorSessaoEstudo UUID da sessão de estudo a encerrar
     */
    @Transactional
    public void encerrarSessaoEstudo(UsuarioAutenticadoJwt usuarioAutenticado, UUID identificadorSessaoEstudo) {
        encerrarSessaoEstudo(usuarioAutenticado, identificadorSessaoEstudo, null);
    }

    /**
     * Grava opcionalmente o intervalo final pendente e encerra a sessão de estudo na mesma transação.
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @param identificadorSessaoEstudo UUID da sessão de estudo a encerrar
     * @param intervaloFinal intervalo final opcional a ser persistido antes do encerramento
     */
    @Transactional
    public void encerrarSessaoEstudo(UsuarioAutenticadoJwt usuarioAutenticado, UUID identificadorSessaoEstudo,
            DadosEventoTempoEstudo intervaloFinal) {
        Objects.requireNonNull(usuarioAutenticado, "O usuario autenticado eh obrigatorio.");
        if (intervaloFinal != null) {
            if (identificadorSessaoEstudo != null && !identificadorSessaoEstudo.equals(intervaloFinal.identificadorSessaoEstudo())) {
                throw new IllegalArgumentException("Intervalo final pertence a outra sessao.");
            }
            identificadorSessaoEstudo = intervaloFinal.identificadorSessaoEstudo();
            registrarIntervaloTempoEstudo(usuarioAutenticado, intervaloFinal);
        }
        repositorioMetricasEstudo.encerrarSessaoEstudo(usuarioAutenticado.identificadorUnicoJogador(), identificadorSessaoEstudo);
    }

    /**
     * Consolida o dashboard do jogador combinando perfil, aparência 2D, métricas da view
     * {@code player_metrics}, tentativa aberta e histórico de ciclos (RF-22 e RF-23).
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @return resumo completo para renderização do dashboard do jogador
     */
    public ResumoDashboardJogador montarDashboardJogador(UsuarioAutenticadoJwt usuarioAutenticado) {
        Objects.requireNonNull(usuarioAutenticado, "O usuario autenticado eh obrigatorio.");
        UUID identificadorJogador = usuarioAutenticado.identificadorUnicoJogador();

        RegistroPerfilComProgresso perfilAtual = repositorioPerfilEProgresso
                .buscarPerfilComProgresso(identificadorJogador)
                .orElseThrow(() -> new IllegalStateException(
                        "Perfil do jogador nao inicializado. Sincronize a sessao primeiro."));

        RegistroAparenciaHeroi2D aparenciaPadrao2D = repositorioCatalogoBanco
                .buscarAparenciaPadraoHeroi()
                .orElse(null);

        RegistroMetricasConsolidadasJogador metricasConsolidadas = repositorioMetricasEstudo
                .buscarMetricasConsolidadas(identificadorJogador)
                .orElse(new RegistroMetricasConsolidadasJogador(identificadorJogador, 0L, 0L, 0L, 0L, 0L));

        RegistroTentativaCiclo tentativaCicloAberta = repositorioPerfilEProgresso
                .buscarTentativaCicloAberta(identificadorJogador)
                .orElse(null);

        List<RegistroHistoricoCicloBanco> historicoCiclos =
                repositorioMetricasEstudo.listarHistoricoCiclos(identificadorJogador);

        return new ResumoDashboardJogador(
                identificadorJogador,
                perfilAtual.apelidoHeroi(),
                usuarioAutenticado.urlFotoPerfilGoogle(),
                perfilAtual.nivelExperienciaBanco(),
                perfilAtual.canalAquisicaoBanco(),
                perfilAtual.codigoArmamentoPreferido(),
                aparenciaPadrao2D,
                perfilAtual.maiorCicloDesbloqueado(),
                perfilAtual.calcularAndarMaiorCheckpoint(),
                metricasConsolidadas.totalVitoriasAndares(),
                metricasConsolidadas.totalAndaresDistintosVencidos(),
                metricasConsolidadas.totalSegundosAtivosEstudo(),
                metricasConsolidadas.sequenciaAtualDiasAtivos(),
                metricasConsolidadas.maiorSequenciaDiasAtivos(),
                LIMITE_INATIVIDADE_SESSAO_SEGUNDOS,
                tentativaCicloAberta,
                historicoCiclos);
    }

    /**
     * Lista o histórico de tentativas de ciclo do jogador autenticado.
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @return lista ordenada do histórico de runs do jogador
     */
    public List<RegistroHistoricoCicloBanco> listarHistoricoCiclos(UsuarioAutenticadoJwt usuarioAutenticado) {
        Objects.requireNonNull(usuarioAutenticado, "O usuario autenticado eh obrigatorio.");
        return repositorioMetricasEstudo.listarHistoricoCiclos(usuarioAutenticado.identificadorUnicoJogador());
    }

    /**
     * Resultado retornado ao abrir ou recuperar uma sessão ativa de estudo.
     *
     * @param identificadorSessaoEstudo UUID da sessão ativa
     * @param limiteInatividadeSegundos limite configurado de inatividade antes da pausa automática
     */
    public record ResultadoAberturaSessaoEstudo(
            UUID identificadorSessaoEstudo,
            int limiteInatividadeSegundos) {
    }

    /**
     * Dados de um intervalo de tempo ativo de estudo enviado pelo cliente.
     *
     * @param identificadorSessaoEstudo UUID da sessão de estudo
     * @param numeroSequenciaEvento número sequencial não negativo do evento
     * @param identificadorTentativaAndarOpcional UUID opcional da tentativa de andar vinculada
     * @param inicioIntervalo data/hora de início do intervalo
     * @param fimIntervalo data/hora de término do intervalo
     * @param segundosAtivosNoIntervalo quantidade de segundos ativos medidos no intervalo
     */
    public record DadosEventoTempoEstudo(
            UUID identificadorSessaoEstudo,
            long numeroSequenciaEvento,
            UUID identificadorTentativaAndarOpcional,
            OffsetDateTime inicioIntervalo,
            OffsetDateTime fimIntervalo,
            int segundosAtivosNoIntervalo) {

        void validar() {
            Objects.requireNonNull(identificadorSessaoEstudo(), "O id da sessao de estudo eh obrigatorio.");
            Objects.requireNonNull(inicioIntervalo(), "O inicio do intervalo eh obrigatorio.");
            Objects.requireNonNull(fimIntervalo(), "O fim do intervalo eh obrigatorio.");

            if (numeroSequenciaEvento() < 0) {
                throw new IllegalArgumentException("Numero de sequencia do evento nao pode ser negativo.");
            }
            if (segundosAtivosNoIntervalo() < 0) {
                throw new IllegalArgumentException("Segundos ativos nao podem ser negativos.");
            }
            if (fimIntervalo().isBefore(inicioIntervalo())) {
                throw new IllegalArgumentException("Fim do intervalo nao pode ser anterior ao inicio.");
            }

            long duracaoTotalIntervaloSegundos = Duration.between(
                    inicioIntervalo(),
                    fimIntervalo()).getSeconds();
            if (segundosAtivosNoIntervalo() > duracaoTotalIntervaloSegundos) {
                throw new IllegalArgumentException(
                        "Segundos ativos informados excedem a duracao real do intervalo.");
            }
        }

        Map<String, Object> paraComandoBanco() {
            validar();
            Objects.requireNonNull(identificadorTentativaAndarOpcional, "O intervalo do combate exige tentativa de andar.");
            return Map.of("identificadorSessaoEstudo", identificadorSessaoEstudo.toString(),
                    "identificadorTentativaAndarOpcional", identificadorTentativaAndarOpcional.toString(),
                    "numeroSequenciaEvento", numeroSequenciaEvento,
                    "inicioIntervalo", inicioIntervalo.toInstant().toString(),
                    "fimIntervalo", fimIntervalo.toInstant().toString(),
                    "segundosAtivosNoIntervalo", segundosAtivosNoIntervalo);
        }
    }

    /**
     * Resumo completo do dashboard consolidado do jogador.
     *
     * @param identificadorUnicoJogador UUID único do jogador
     * @param apelidoHeroi apelido configurado para o herói
     * @param urlFotoPerfilGoogle URL da foto de perfil Google
     * @param nivelExperiencia nível de experiência declarado no onboarding
     * @param canalAquisicao canal de aquisição informado no onboarding
     * @param codigoArmamentoPreferido código do armamento preferido do jogador
     * @param aparenciaPadrao2D dados da aparência padrão 2D do herói
     * @param maiorCicloDesbloqueado maior ciclo já desbloqueado
     * @param andarMaiorCheckpoint andar inicial do maior checkpoint desbloqueado
     * @param totalVitoriasAndares quantidade total de andares vencidos
     * @param totalAndaresDistintosVencidos quantidade de andares distintos superados
     * @param totalSegundosAtivosEstudo total acumulado de segundos ativos de estudo
     * @param sequenciaAtualDiasAtivos sequência atual (streak) de dias consecutivos ativos
     * @param maiorSequenciaDiasAtivos maior sequência histórica de dias consecutivos ativos
     * @param limiteInatividadeSegundos limite de inatividade da sessão em segundos
     * @param tentativaCicloAberta tentativa de ciclo atualmente aberta, ou {@code null}
     * @param historicoTentativasCiclo lista histórica de tentativas de ciclo do jogador
     */
    public record ResumoDashboardJogador(
            UUID identificadorUnicoJogador,
            String apelidoHeroi,
            String urlFotoPerfilGoogle,
            String nivelExperiencia,
            String canalAquisicao,
            String codigoArmamentoPreferido,
            RegistroAparenciaHeroi2D aparenciaPadrao2D,
            int maiorCicloDesbloqueado,
            int andarMaiorCheckpoint,
            long totalVitoriasAndares,
            long totalAndaresDistintosVencidos,
            long totalSegundosAtivosEstudo,
            long sequenciaAtualDiasAtivos,
            long maiorSequenciaDiasAtivos,
            int limiteInatividadeSegundos,
            RegistroTentativaCiclo tentativaCicloAberta,
            List<RegistroHistoricoCicloBanco> historicoTentativasCiclo) {
    }
}
