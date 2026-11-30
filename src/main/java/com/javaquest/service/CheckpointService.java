package com.javaquest.service;

import com.javaquest.dominio.TipoArmamentoHeroi;
import com.javaquest.repository.ExecutorComandoBancoJogador;
import com.javaquest.repository.RepositorioCatalogoBancoSupabase;
import com.javaquest.repository.RepositorioCatalogoBancoSupabase.RegistroAndarCatalogo;
import com.javaquest.repository.RepositorioCatalogoBancoSupabase.RegistroCicloCatalogo;
import com.javaquest.repository.RepositorioPerfilEProgressoSupabase;
import com.javaquest.repository.RepositorioPerfilEProgressoSupabase.RegistroPerfilComProgresso;
import com.javaquest.repository.RepositorioPerfilEProgressoSupabase.RegistroTentativaCiclo;
import com.javaquest.seguranca.UsuarioAutenticadoJwt;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

/**
 * Serviço responsável pelo gerenciamento da trilha de ciclos, checkpoints permanentes
 * (andares 1, 11, 21, 31...) e ciclo de vida das tentativas de ciclo ({@code PREPARING}, {@code ACTIVE},
 * {@code ABANDONED}) integradas ao Supabase (RF-08 a RF-12 e RF-15).
 */
@Service
public class CheckpointService {

    /**
     * Quantidade fixa de andares que compõem cada ciclo da torre (9 andares normais + 1 chefe).
     */
    public static final int QUANTIDADE_ANDARES_POR_CICLO = 10;

    private final ExecutorComandoBancoJogador executorComandoBancoJogador;
    private final RepositorioCatalogoBancoSupabase repositorioCatalogoBanco;
    private final RepositorioPerfilEProgressoSupabase repositorioPerfilEProgresso;

    /**
     * Inicializa o serviço de checkpoints e trilha de ciclos.
     *
     * @param executorComandoBancoJogador executor transacional de comandos idempotentes no Supabase
     * @param repositorioCatalogoBanco repositório do catálogo de ciclos e andares
     * @param repositorioPerfilEProgresso repositório de perfil, progresso e runs do jogador
     */
    public CheckpointService(
            ExecutorComandoBancoJogador executorComandoBancoJogador,
            RepositorioCatalogoBancoSupabase repositorioCatalogoBanco,
            RepositorioPerfilEProgressoSupabase repositorioPerfilEProgresso) {
        this.executorComandoBancoJogador = Objects.requireNonNull(executorComandoBancoJogador);
        this.repositorioCatalogoBanco = Objects.requireNonNull(repositorioCatalogoBanco);
        this.repositorioPerfilEProgresso = Objects.requireNonNull(repositorioPerfilEProgresso);
    }

    /**
     * Verifica se um andar corresponde a um checkpoint permanente (primeiro andar de um ciclo: 1, 11, 21, 31...).
     *
     * @param numeroAndarNaTorre número do andar na torre
     * @return {@code true} se o andar for um checkpoint permanente
     */
    public boolean ehAndarDeCheckpoint(int numeroAndarNaTorre) {
        return numeroAndarNaTorre > 0 && ((numeroAndarNaTorre - 1) % QUANTIDADE_ANDARES_POR_CICLO == 0);
    }

    /**
     * Calcula o andar inicial de checkpoint para o número de ciclo informado.
     *
     * @param numeroCicloInformado número do ciclo (maior que zero)
     * @return número do andar inicial do ciclo (ex.: ciclo 1 -&gt; 1, ciclo 2 -&gt; 11)
     * @throws IllegalArgumentException caso {@code numeroCicloInformado} seja menor ou igual a zero
     */
    public static int calcularAndarCheckpointDoCiclo(int numeroCicloInformado) {
        if (numeroCicloInformado <= 0) {
            throw new IllegalArgumentException("Numero do ciclo precisa ser maior que zero.");
        }
        return (QUANTIDADE_ANDARES_POR_CICLO * (numeroCicloInformado - 1)) + 1;
    }

    /**
     * Calcula o próximo andar de checkpoint desbloqueado imediatamente após derrotar o chefe de um ciclo.
     *
     * @param numeroAndarChefe número do andar do chefe (múltiplo positivo de 10)
     * @return número do andar do próximo checkpoint (ex.: 10 -&gt; 11, 20 -&gt; 21)
     * @throws IllegalArgumentException caso o andar informado não seja um andar de chefe
     */
    public int calcularProximoCheckpointAposChefe(int numeroAndarChefe) {
        if (numeroAndarChefe <= 0 || numeroAndarChefe % QUANTIDADE_ANDARES_POR_CICLO != 0) {
            throw new IllegalArgumentException("O andar " + numeroAndarChefe + " nao eh um andar de chefe.");
        }
        return numeroAndarChefe + 1;
    }

    /**
     * Monta a visão completa da trilha de ciclos publicados, seus andares e o status de desbloqueio
     * do jogador, incluindo a tentativa de ciclo aberta caso exista (RF-09 e RF-12).
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @return resumo estruturado da trilha de ciclos e andares
     */
    public ResumoTrilhaCiclosJogador listarTrilhaCiclosEAndares(UsuarioAutenticadoJwt usuarioAutenticado) {
        Objects.requireNonNull(usuarioAutenticado, "O usuario autenticado eh obrigatorio.");
        UUID identificadorJogador = usuarioAutenticado.identificadorUnicoJogador();

        RegistroPerfilComProgresso perfilAtual = repositorioPerfilEProgresso
                .buscarPerfilComProgresso(identificadorJogador)
                .orElseThrow(() -> new IllegalStateException(
                        "Perfil do jogador nao inicializado. Sincronize a sessao primeiro."));

        int maiorCicloLiberado = perfilAtual.maiorCicloDesbloqueado();
        int andarMaiorCheckpoint = calcularAndarCheckpointDoCiclo(maiorCicloLiberado);

        List<RegistroCicloCatalogo> ciclosNoBanco = repositorioCatalogoBanco.listarTodosCiclos();
        List<ItemCicloNaTrilha> itensTrilha = new ArrayList<>();

        boolean maiorCicloEstaPublicado = false;
        for (RegistroCicloCatalogo cicloAtual : ciclosNoBanco) {
            boolean desbloqueado = cicloAtual.numeroCiclo() <= maiorCicloLiberado;
            if (!cicloAtual.cicloEstaPublicado()) {
                continue;
            }

            if (cicloAtual.numeroCiclo() == maiorCicloLiberado) {
                maiorCicloEstaPublicado = true;
            }

            List<RegistroAndarCatalogo> andaresDoCiclo =
                    repositorioCatalogoBanco.listarAndaresPorCiclo(cicloAtual.numeroCiclo());

            itensTrilha.add(new ItemCicloNaTrilha(
                    cicloAtual.numeroCiclo(),
                    cicloAtual.tituloCiclo(),
                    cicloAtual.andarInicial(),
                    cicloAtual.andarFinal(),
                    calcularAndarCheckpointDoCiclo(cicloAtual.numeroCiclo()),
                    desbloqueado,
                    true,
                    desbloqueado,
                    andaresDoCiclo));
        }

        // adendo RF-10/RF-19: jogador pode ter checkpoint 11/21 liberado msm antes do ciclo seguinte ser publicado
        boolean aguardandoPublicacaoProximoCiclo = !maiorCicloEstaPublicado;

        Optional<EstadoTentativaCicloAtual> tentativaCicloAberta =
                obterTentativaCicloAberta(usuarioAutenticado);

        return new ResumoTrilhaCiclosJogador(
                maiorCicloLiberado,
                andarMaiorCheckpoint,
                aguardandoPublicacaoProximoCiclo,
                tentativaCicloAberta.orElse(null),
                List.copyOf(itensTrilha));
    }

    /**
     * Consulta se o jogador possui alguma tentativa de ciclo aberta ({@code PREPARING} ou {@code ACTIVE}).
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @return {@link Optional} com o estado da tentativa aberta
     */
    public Optional<EstadoTentativaCicloAtual> obterTentativaCicloAberta(UsuarioAutenticadoJwt usuarioAutenticado) {
        Objects.requireNonNull(usuarioAutenticado, "O usuario autenticado eh obrigatorio.");
        return repositorioPerfilEProgresso
                .buscarTentativaCicloAberta(usuarioAutenticado.identificadorUnicoJogador())
                .map(this::mapearEstadoTentativaCiclo);
    }

    /**
     * Abre uma nova tentativa de ciclo em estado {@code PREPARING} com 3 vidas e 3 dicas restauradas
     * a partir do checkpoint inicial do ciclo escolhido (RF-08, RF-11, RF-12 e RF-15).
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @param chaveIdempotenciaRequisicao chave opcional de idempotência
     * @param numeroCicloDesejado número do ciclo desbloqueado a ser iniciado
     * @param armamentoEscolhido armamento selecionado para a tentativa
     * @return dados iniciais da tentativa de ciclo criada
     */
    public ResultadoPreparacaoCiclo prepararNovaTentativaCiclo(
            UsuarioAutenticadoJwt usuarioAutenticado,
            UUID chaveIdempotenciaRequisicao,
            int numeroCicloDesejado,
            TipoArmamentoHeroi armamentoEscolhido) {
        Objects.requireNonNull(usuarioAutenticado, "O usuario autenticado eh obrigatorio.");
        if (numeroCicloDesejado <= 0) {
            throw new IllegalArgumentException("Numero do ciclo precisa ser maior que zero.");
        }
        Objects.requireNonNull(armamentoEscolhido, "Armamento da tentativa de ciclo eh obrigatorio.");

        UUID chaveSegura = chaveIdempotenciaRequisicao != null
                ? chaveIdempotenciaRequisicao
                : UUID.randomUUID();

        // payload exato esperado por javaquest.command('prepare') no Supabase
        Map<String, Object> payloadPreparacaoBanco = new LinkedHashMap<>();
        payloadPreparacaoBanco.put("cycle", numeroCicloDesejado);
        payloadPreparacaoBanco.put("weapon", armamentoEscolhido.getCodigoArmamentoBanco());

        JsonNode respostaBanco = executorComandoBancoJogador.executarComandoIdempotente(
                usuarioAutenticado.identificadorUnicoJogador(),
                chaveSegura,
                "prepare",
                payloadPreparacaoBanco);

        UUID identificadorRunCriada = UUID.fromString(respostaBanco.path("run_id").asString());
        int quantidadeVidas = respostaBanco.path("lives").asInt(3);
        int quantidadeDicas = respostaBanco.path("hints").asInt(3);

        return new ResultadoPreparacaoCiclo(
                identificadorRunCriada,
                numeroCicloDesejado,
                calcularAndarCheckpointDoCiclo(numeroCicloDesejado),
                armamentoEscolhido.getCodigoArmamentoBanco(),
                "PREPARING",
                quantidadeVidas,
                quantidadeDicas,
                true);
    }

    /**
     * Troca o armamento equipado enquanto a tentativa de ciclo ainda está em {@code PREPARING},
     * antes do início do primeiro andar (RF-08).
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @param chaveIdempotenciaRequisicao chave opcional de idempotência
     * @param identificadorTentativaCiclo UUID da tentativa de ciclo em preparação
     * @param novoArmamentoEscolhido novo armamento desejado
     * @return confirmação do armamento atualizado na run
     */
    public ResultadoTrocaArmamentoCiclo trocarArmamentoEmPreparacao(
            UsuarioAutenticadoJwt usuarioAutenticado,
            UUID chaveIdempotenciaRequisicao,
            UUID identificadorTentativaCiclo,
            TipoArmamentoHeroi novoArmamentoEscolhido) {
        Objects.requireNonNull(usuarioAutenticado, "O usuario autenticado eh obrigatorio.");
        Objects.requireNonNull(identificadorTentativaCiclo, "O id da tentativa de ciclo eh obrigatorio.");
        Objects.requireNonNull(novoArmamentoEscolhido, "O novo armamento eh obrigatorio.");

        UUID chaveSegura = chaveIdempotenciaRequisicao != null
                ? chaveIdempotenciaRequisicao
                : UUID.randomUUID();

        Map<String, Object> payloadTrocaArma = new LinkedHashMap<>();
        payloadTrocaArma.put("run_id", identificadorTentativaCiclo.toString());
        payloadTrocaArma.put("weapon", novoArmamentoEscolhido.getCodigoArmamentoBanco());

        JsonNode respostaBanco = executorComandoBancoJogador.executarComandoIdempotente(
                usuarioAutenticado.identificadorUnicoJogador(),
                chaveSegura,
                "weapon",
                payloadTrocaArma);

        String codigoArmaConfirmada = respostaBanco.path("weapon").asString(
                novoArmamentoEscolhido.getCodigoArmamentoBanco());

        return new ResultadoTrocaArmamentoCiclo(identificadorTentativaCiclo, codigoArmaConfirmada);
    }

    /**
     * Encerra por abandono uma tentativa de ciclo aberta, preservando histórico e tempo ativo.
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @param chaveIdempotenciaRequisicao chave opcional de idempotência
     * @param identificadorTentativaCiclo UUID da tentativa de ciclo a abandonar
     * @return resultado confirmando o status final da tentativa
     */
    public ResultadoAbandonoCiclo abandonarTentativaCiclo(
            UsuarioAutenticadoJwt usuarioAutenticado,
            UUID chaveIdempotenciaRequisicao,
            UUID identificadorTentativaCiclo) {
        return abandonarTentativaCiclo(usuarioAutenticado, chaveIdempotenciaRequisicao, identificadorTentativaCiclo, null);
    }

    /**
     * Encerra por abandono uma tentativa de ciclo aberta gravando opcionalmente o intervalo final
     * de tempo de estudo na mesma operação atômica.
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @param chaveIdempotenciaRequisicao chave opcional de idempotência
     * @param identificadorTentativaCiclo UUID da tentativa de ciclo a abandonar
     * @param intervaloFinal intervalo final opcional de tempo ativo de estudo
     * @return resultado confirmando o status final da tentativa
     */
    public ResultadoAbandonoCiclo abandonarTentativaCiclo(
            UsuarioAutenticadoJwt usuarioAutenticado, UUID chaveIdempotenciaRequisicao,
            UUID identificadorTentativaCiclo, MetricasService.DadosEventoTempoEstudo intervaloFinal) {
        Objects.requireNonNull(usuarioAutenticado, "O usuario autenticado eh obrigatorio.");
        Objects.requireNonNull(identificadorTentativaCiclo, "O id da tentativa de ciclo eh obrigatorio.");

        UUID chaveSegura = chaveIdempotenciaRequisicao != null
                ? chaveIdempotenciaRequisicao
                : UUID.randomUUID();

        Map<String, Object> payloadAbandono = new LinkedHashMap<>();
        payloadAbandono.put("run_id", identificadorTentativaCiclo.toString());
        if (intervaloFinal != null) {
            payloadAbandono.put("study_interval", intervaloFinal.paraComandoBanco());
        }

        JsonNode respostaBanco = executorComandoBancoJogador.executarComandoIdempotente(
                usuarioAutenticado.identificadorUnicoJogador(),
                chaveSegura,
                "abandon",
                payloadAbandono);

        String statusConfirmado = respostaBanco.path("status").asString("ABANDONED");
        return new ResultadoAbandonoCiclo(identificadorTentativaCiclo, statusConfirmado);
    }

    private EstadoTentativaCicloAtual mapearEstadoTentativaCiclo(RegistroTentativaCiclo registroRun) {
        // arma fica liberada pra troca soh antes de iniciar o primeiro andar (status PREPARING)
        boolean podeTrocarArmamento = "PREPARING".equalsIgnoreCase(registroRun.statusTentativaCiclo());
        return new EstadoTentativaCicloAtual(
                registroRun.identificadorTentativaCiclo(),
                registroRun.numeroCiclo(),
                registroRun.codigoArmamentoFixo(),
                registroRun.statusTentativaCiclo(),
                registroRun.numeroAndarAtual(),
                calcularAndarCheckpointDoCiclo(registroRun.numeroCiclo()),
                registroRun.quantidadeVidasRestantes(),
                registroRun.quantidadeDicasRestantes(),
                podeTrocarArmamento);
    }

    /**
     * Item descritivo de um ciclo na trilha de progressão do jogador.
     *
     * @param numeroCiclo número sequencial do ciclo
     * @param tituloCiclo título temático do ciclo
     * @param andarInicial primeiro andar do ciclo
     * @param andarFinal último andar (chefe) do ciclo
     * @param andarCheckpointInicial andar de checkpoint permanente correspondente ao ciclo
     * @param desbloqueadoParaJogador indica se o jogador já desbloqueou este ciclo
     * @param publicadoNoCatalogo indica se o ciclo está publicado no catálogo
     * @param disponivelParaJogar indica se o ciclo pode ser iniciado agora pelo jogador
     * @param andaresDoCiclo lista dos andares cadastrados neste ciclo
     */
    public record ItemCicloNaTrilha(
            int numeroCiclo,
            String tituloCiclo,
            int andarInicial,
            int andarFinal,
            int andarCheckpointInicial,
            boolean desbloqueadoParaJogador,
            boolean publicadoNoCatalogo,
            boolean disponivelParaJogar,
            List<RegistroAndarCatalogo> andaresDoCiclo) {
    }

    /**
     * Estado consolidado da tentativa de ciclo atualmente aberta para o jogador.
     *
     * @param identificadorTentativaCiclo UUID da tentativa de ciclo
     * @param numeroCiclo número do ciclo em andamento
     * @param codigoArmamentoFixo código do armamento associado à run
     * @param statusTentativaCiclo status atual ({@code PREPARING} ou {@code ACTIVE})
     * @param numeroAndarAtual número do andar em que o jogador se encontra
     * @param andarCheckpointDoCiclo andar inicial de checkpoint do ciclo
     * @param quantidadeVidasRestantes saldo atual de vidas
     * @param quantidadeDicasRestantes saldo atual de dicas
     * @param podeTrocarArmamentoAgora indica se a troca de armamento ainda é permitida
     */
    public record EstadoTentativaCicloAtual(
            UUID identificadorTentativaCiclo,
            int numeroCiclo,
            String codigoArmamentoFixo,
            String statusTentativaCiclo,
            int numeroAndarAtual,
            int andarCheckpointDoCiclo,
            int quantidadeVidasRestantes,
            int quantidadeDicasRestantes,
            boolean podeTrocarArmamentoAgora) {
    }

    /**
     * Resumo completo da trilha de ciclos, checkpoints e run ativa do jogador.
     *
     * @param maiorCicloDesbloqueado maior ciclo já desbloqueado pelo jogador
     * @param andarMaiorCheckpointDesbloqueado andar inicial do maior checkpoint desbloqueado
     * @param proximoCicloAguardandoPublicacao indica se o próximo ciclo desbloqueado ainda não foi publicado
     * @param tentativaCicloAberta tentativa de ciclo aberta atualmente, ou {@code null} se não houver
     * @param ciclosDaTrilha lista dos ciclos publicados disponíveis na trilha
     */
    public record ResumoTrilhaCiclosJogador(
            int maiorCicloDesbloqueado,
            int andarMaiorCheckpointDesbloqueado,
            boolean proximoCicloAguardandoPublicacao,
            EstadoTentativaCicloAtual tentativaCicloAberta,
            List<ItemCicloNaTrilha> ciclosDaTrilha) {
    }

    /**
     * Resultado devolvido após a preparação de uma nova tentativa de ciclo.
     *
     * @param identificadorTentativaCiclo UUID da run criada
     * @param numeroCiclo número do ciclo iniciado
     * @param andarInicialDoCiclo andar de checkpoint inicial da run
     * @param codigoArmamentoSelecionado código do armamento escolhido
     * @param statusTentativaCiclo status inicial da tentativa ({@code PREPARING})
     * @param quantidadeVidasIniciais total de vidas restauradas para a run
     * @param quantidadeDicasIniciais total de dicas restauradas para a run
     * @param podeTrocarArmamentoAgora indica que a troca de armamento está liberada antes do 1º andar
     */
    public record ResultadoPreparacaoCiclo(
            UUID identificadorTentativaCiclo,
            int numeroCiclo,
            int andarInicialDoCiclo,
            String codigoArmamentoSelecionado,
            String statusTentativaCiclo,
            int quantidadeVidasIniciais,
            int quantidadeDicasIniciais,
            boolean podeTrocarArmamentoAgora) {
    }

    /**
     * Resultado devolvido após a troca de armamento de uma run em preparação.
     *
     * @param identificadorTentativaCiclo UUID da run atualizada
     * @param codigoArmamentoAtualizado código do novo armamento confirmado pelo banco
     */
    public record ResultadoTrocaArmamentoCiclo(
            UUID identificadorTentativaCiclo,
            String codigoArmamentoAtualizado) {
    }

    /**
     * Resultado devolvido após o abandono de uma tentativa de ciclo.
     *
     * @param identificadorTentativaCiclo UUID da run encerrada
     * @param statusFinalCiclo status final confirmado ({@code ABANDONED})
     */
    public record ResultadoAbandonoCiclo(
            UUID identificadorTentativaCiclo,
            String statusFinalCiclo) {
    }
}
