package com.javaquest.service;

import com.javaquest.repository.ExecutorComandoBancoJogador;
import com.javaquest.repository.RepositorioCatalogoBancoSupabase;
import com.javaquest.repository.RepositorioCatalogoBancoSupabase.RegistroAparenciaHeroi2D;
import com.javaquest.repository.RepositorioMetricasEstudoSupabase;
import com.javaquest.repository.RepositorioPerfilEProgressoSupabase;
import com.javaquest.repository.RepositorioPerfilEProgressoSupabase.RegistroPerfilComProgresso;
import com.javaquest.seguranca.UsuarioAutenticadoJwt;
import com.javaquest.repository.RepositorioSessoesAutenticadas;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;
import java.util.Objects;
import com.javaquest.repository.RepositorioMetricasEstudoSupabase.RegistroMetricasConsolidadasJogador;
import com.javaquest.repository.RepositorioPerfilEProgressoSupabase.RegistroTentativaCiclo;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Serviço responsável pela autenticação integrada ao Supabase Auth (Google OAuth 2.0),
 * sincronização idempotente de perfil/progresso no primeiro acesso, abertura da sessão de estudo
 * e encerramento seguro da sessão autenticada (RF-01, RF-02 e RF-05).
 */
@Service
public class AutenticacaoService {

    private final RepositorioSessoesAutenticadas sessoesAutenticadas;
    private final MetricasService metricasService;
    private final ExecutorComandoBancoJogador executorComandoBancoJogador;
    private final RepositorioPerfilEProgressoSupabase repositorioPerfilEProgresso;
    private final RepositorioCatalogoBancoSupabase repositorioCatalogoBanco;
    private final RepositorioMetricasEstudoSupabase repositorioMetricasEstudo;

    /**
     * Inicializa o serviço de autenticação com os repositórios e serviços necessários.
     *
     * @param executorComandoBancoJogador executor transacional de comandos idempotentes no Supabase
     * @param repositorioPerfilEProgresso repositório de perfil e progresso do jogador
     * @param repositorioCatalogoBanco repositório de catálogos visuais 2D
     * @param repositorioMetricasEstudo repositório de métricas e sessões de estudo
     * @param metricasService serviço responsável pelo encerramento da sessão de estudo
     * @param sessoesAutenticadas repositório de revogação de sessões JWT encerradas
     */
    public AutenticacaoService(
            ExecutorComandoBancoJogador executorComandoBancoJogador,
            RepositorioPerfilEProgressoSupabase repositorioPerfilEProgresso,
            RepositorioCatalogoBancoSupabase repositorioCatalogoBanco,
            RepositorioMetricasEstudoSupabase repositorioMetricasEstudo,
            MetricasService metricasService, RepositorioSessoesAutenticadas sessoesAutenticadas) {
        this.sessoesAutenticadas = Objects.requireNonNull(sessoesAutenticadas);
        this.metricasService = Objects.requireNonNull(metricasService);
        this.executorComandoBancoJogador = Objects.requireNonNull(executorComandoBancoJogador);
        this.repositorioPerfilEProgresso = Objects.requireNonNull(repositorioPerfilEProgresso);
        this.repositorioCatalogoBanco = Objects.requireNonNull(repositorioCatalogoBanco);
        this.repositorioMetricasEstudo = Objects.requireNonNull(repositorioMetricasEstudo);
    }

    /**
     * Sincroniza a conta Google autenticada com o banco Supabase via {@code command('register')},
     * cria o perfil no primeiro acesso (ou recupera o estado salvo), abre a sessão de estudo
     * e devolve os metadados consolidados para inicialização da interface (RF-01 e RF-02).
     *
     * @param usuarioAutenticado dados do jogador extraídos do JWT validado
     * @param chaveIdempotenciaRequisicao chave opcional de idempotência para retentativas seguras
     * @return resumo completo da sincronização de sessão do jogador
     */
    public ResultadoSincronizacaoGoogle sincronizarSessaoComGoogle(
            UsuarioAutenticadoJwt usuarioAutenticado,
            UUID chaveIdempotenciaRequisicao) {
        Objects.requireNonNull(usuarioAutenticado, "O usuario autenticado pelo JWT eh obrigatorio.");
        UUID chaveSegura = chaveIdempotenciaRequisicao != null
                ? chaveIdempotenciaRequisicao
                : UUID.randomUUID();
        UUID identificadorJogador = usuarioAutenticado.identificadorUnicoJogador();

        boolean primeiroAcessoJogador = executorComandoBancoJogador.executarComandoIdempotente(
                identificadorJogador, chaveSegura, "register", Map.of()).required("created").asBoolean();

        // abre ou recupera a sessao unica de estudo ativa pro cronometro (RF-24)
        UUID identificadorSessaoEstudoAtiva =
                repositorioMetricasEstudo.abrirOuRecuperarSessaoEstudo(identificadorJogador);

        RegistroPerfilComProgresso perfilAtualizado = repositorioPerfilEProgresso
                .buscarPerfilComProgresso(identificadorJogador)
                .orElseThrow(() -> new IllegalStateException("Perfil do jogador nao encontrado apos registro."));

        RegistroAparenciaHeroi2D aparenciaPadrao2D = repositorioCatalogoBanco
                .buscarAparenciaPadraoHeroi()
                .orElse(null);

        boolean onboardingPendente = !perfilAtualizado.onboardingFoiConcluido();
        String apelidoSugeridoPrimeiroNome = onboardingPendente
                ? limitarSugestaoApelido(usuarioAutenticado.sugerirPrimeiroNomeApelido())
                : perfilAtualizado.apelidoHeroi();

        return new ResultadoSincronizacaoGoogle(
                identificadorJogador,
                usuarioAutenticado.emailContaGoogle(),
                usuarioAutenticado.nomeCompletoContaGoogle(),
                usuarioAutenticado.urlFotoPerfilGoogle(),
                primeiroAcessoJogador,
                onboardingPendente,
                apelidoSugeridoPrimeiroNome,
                identificadorSessaoEstudoAtiva,
                perfilAtualizado,
                aparenciaPadrao2D,
                repositorioPerfilEProgresso.buscarTentativaCicloAberta(identificadorJogador).orElse(null),
                repositorioMetricasEstudo.buscarMetricasConsolidadas(identificadorJogador)
                        .orElseThrow(() -> new IllegalStateException("Metricas do perfil registrado indisponiveis.")));
    }

    /**
     * Encerra a sessão de estudo ativa e revoga o identificador da sessão JWT do jogador (RF-05).
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @param identificadorSessaoEstudoAtiva UUID opcional da sessão de estudo aberta
     */
    @Transactional
    public void encerrarSessaoJogador(
            UsuarioAutenticadoJwt usuarioAutenticado,
            UUID identificadorSessaoEstudoAtiva) {
        encerrarSessaoJogador(usuarioAutenticado, identificadorSessaoEstudoAtiva, null);
    }

    /**
     * Encerra a sessão de estudo ativa registrando opcionalmente o intervalo final de estudo
     * e revoga o identificador da sessão JWT no banco.
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @param identificadorSessaoEstudoAtiva UUID opcional da sessão de estudo aberta
     * @param intervaloFinal intervalo final opcional de tempo ativo antes do logout
     */
    @Transactional
    public void encerrarSessaoJogador(UsuarioAutenticadoJwt usuarioAutenticado, UUID identificadorSessaoEstudoAtiva,
            MetricasService.DadosEventoTempoEstudo intervaloFinal) {
        metricasService.encerrarSessaoEstudo(usuarioAutenticado, identificadorSessaoEstudoAtiva, intervaloFinal);
        sessoesAutenticadas.encerrar(usuarioAutenticado.identificadorUnicoJogador(), usuarioAutenticado.identificadorSessaoAutenticada());
    }

    private String limitarSugestaoApelido(String sugestaoBruta) {
        if (sugestaoBruta == null || sugestaoBruta.isBlank()) {
            return "";
        }
        String sugestaoLimpa = sugestaoBruta.trim();
        // respeita o varchar(30) da coluna nickname no banco
        return sugestaoLimpa.length() > JogadorService.TAMANHO_MAXIMO_APELIDO
                ? sugestaoLimpa.substring(0, JogadorService.TAMANHO_MAXIMO_APELIDO)
                : sugestaoLimpa;
    }

    /**
     * Resultado consolidado retornado após a sincronização do login Google no backend.
     *
     * @param identificadorUnicoJogador UUID único do jogador
     * @param emailContaGoogle e-mail da conta Google autenticada
     * @param nomeCompletoContaGoogle nome completo vindo da conta Google
     * @param urlFotoPerfilGoogle URL da foto de perfil do Google
     * @param primeiroAcesso indica se o perfil foi recém-criado nesta sincronização
     * @param onboardingPendente indica se o jogador ainda precisa concluir o onboarding
     * @param apelidoSugerido apelido sugerido (primeiro nome no onboarding ou apelido já salvo)
     * @param identificadorSessaoEstudoAtiva UUID da sessão de estudo aberta para cronometragem
     * @param perfilComProgresso dados persistidos de perfil e maior ciclo desbloqueado
     * @param aparenciaPadrao2D dados da aparência padrão 2D do herói
     * @param tentativaAtiva tentativa de ciclo aberta atualmente, ou {@code null} se não houver
     * @param metricas métricas consolidadas de desempenho e estudo do jogador
     */
    public record ResultadoSincronizacaoGoogle(
            UUID identificadorUnicoJogador,
            String emailContaGoogle,
            String nomeCompletoContaGoogle,
            String urlFotoPerfilGoogle,
            boolean primeiroAcesso,
            boolean onboardingPendente,
            String apelidoSugerido,
            UUID identificadorSessaoEstudoAtiva,
            RegistroPerfilComProgresso perfilComProgresso,
            RegistroAparenciaHeroi2D aparenciaPadrao2D,
            RegistroTentativaCiclo tentativaAtiva,
            RegistroMetricasConsolidadasJogador metricas) {
    }
}
