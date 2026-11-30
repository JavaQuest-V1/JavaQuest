package com.javaquest.service;

import com.javaquest.dominio.AcaoHeroi;
import com.javaquest.dominio.CategoriaErro;
import com.javaquest.dominio.DefinicaoVarianteDesafioBlocos;
import com.javaquest.dominio.InstanciaDesafioBlocosPublica;
import com.javaquest.dominio.RespostaBlocosEnviadaJogador;
import com.javaquest.dominio.ResultadoExecucaoSubmissao;
import com.javaquest.dominio.ResultadoValidacaoBlocosJava;
import com.javaquest.dominio.SubmissaoCodigo;
import com.javaquest.repository.ExecutorComandoBancoJogador;
import com.javaquest.repository.RepositorioCatalogoBancoSupabase;
import com.javaquest.repository.RepositorioCatalogoBancoSupabase.RegistroInimigoAndar;
import com.javaquest.repository.RepositorioPerfilEProgressoSupabase;
import com.javaquest.repository.RepositorioPerfilEProgressoSupabase.RegistroTentativaAndar;
import com.javaquest.repository.RepositorioPerfilEProgressoSupabase.RegistroTentativaCiclo;
import com.javaquest.seguranca.UsuarioAutenticadoJwt;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

/**
 * Serviço central de combate na arena responsável pelo início de andares com sorteio rogue-lite,
 * validação de submissões em blocos fora da transação JDBC e persistência atômica no Supabase
 * (RF-13 a RF-21 e RNF-09).
 */
@Service
public class CombateService {

    /**
     * Quantidade padrão de andares que compõem cada ciclo da torre.
     */
    public static final int QUANTIDADE_ANDARES_POR_CICLO = 10;

    private final ProvedorCatalogoDesafiosBlocos provedorCatalogoDesafiosBlocos;
    private final SorteadorVarianteDesafioService sorteadorVarianteDesafioService;
    private final GeradorInstanciaDesafioBlocos geradorInstanciaDesafioBlocos;
    private final ValidacaoJavaService validacaoJavaService;
    private final ExecutorComandoBancoJogador executorComandoBancoJogador;
    private final RepositorioCatalogoBancoSupabase repositorioCatalogoBanco;
    private final RepositorioPerfilEProgressoSupabase repositorioPerfilEProgresso;

    /**
     * Inicializa o serviço completo de combate integrado ao banco Supabase.
     *
     * @param provedorCatalogoDesafiosBlocos provedor de variantes de desafios em blocos
     * @param sorteadorVarianteDesafioService sorteador anti-memorização de variantes
     * @param geradorInstanciaDesafioBlocos gerador determinístico de instâncias embaralhadas por tentativa
     * @param validacaoJavaService validador de respostas em blocos Java
     * @param executorComandoBancoJogador executor transacional de comandos idempotentes
     * @param repositorioCatalogoBanco repositório de catálogos de inimigos e desafios
     * @param repositorioPerfilEProgresso repositório de runs e tentativas do jogador
     */
    @Autowired
    public CombateService(
            ProvedorCatalogoDesafiosBlocos provedorCatalogoDesafiosBlocos,
            SorteadorVarianteDesafioService sorteadorVarianteDesafioService,
            GeradorInstanciaDesafioBlocos geradorInstanciaDesafioBlocos,
            ValidacaoJavaService validacaoJavaService,
            ExecutorComandoBancoJogador executorComandoBancoJogador,
            RepositorioCatalogoBancoSupabase repositorioCatalogoBanco,
            RepositorioPerfilEProgressoSupabase repositorioPerfilEProgresso) {
        this.provedorCatalogoDesafiosBlocos = Objects.requireNonNull(provedorCatalogoDesafiosBlocos);
        this.sorteadorVarianteDesafioService = Objects.requireNonNull(sorteadorVarianteDesafioService);
        this.geradorInstanciaDesafioBlocos = Objects.requireNonNull(geradorInstanciaDesafioBlocos);
        this.validacaoJavaService = Objects.requireNonNull(validacaoJavaService);
        this.executorComandoBancoJogador = executorComandoBancoJogador;
        this.repositorioCatalogoBanco = repositorioCatalogoBanco;
        this.repositorioPerfilEProgresso = repositorioPerfilEProgresso;
    }

    /**
     * Construtor reduzido voltado a simulações puras e testes unitários do motor de blocos sem acesso ao banco.
     *
     * @param provedorCatalogoDesafiosBlocos provedor de variantes de desafios em blocos
     * @param sorteadorVarianteDesafioService sorteador anti-memorização de variantes
     * @param geradorInstanciaDesafioBlocos gerador determinístico de instâncias embaralhadas
     * @param validacaoJavaService validador de respostas em blocos Java
     */
    public CombateService(
            ProvedorCatalogoDesafiosBlocos provedorCatalogoDesafiosBlocos,
            SorteadorVarianteDesafioService sorteadorVarianteDesafioService,
            GeradorInstanciaDesafioBlocos geradorInstanciaDesafioBlocos,
            ValidacaoJavaService validacaoJavaService) {
        this(
                provedorCatalogoDesafiosBlocos,
                sorteadorVarianteDesafioService,
                geradorInstanciaDesafioBlocos,
                validacaoJavaService,
                null,
                null,
                null);
    }

    // === Fluxo completo integrado ao Supabase (command('start_floor') e command('submit')) ===

    /**
     * Inicia o andar atual de uma run no Supabase via {@code command('start_floor')}, sorteando
     * uma variante anti-memorização e gerando os blocos embaralhados de forma determinística
     * pela semente {@code attempt_id} (RF-20 e RF-21).
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @param chaveIdempotenciaRequisicao chave opcional de idempotência
     * @param identificadorTentativaCiclo UUID da tentativa de ciclo aberta
     * @return visão pública da abertura do andar contendo desafio embaralhado e inimigos
     */
    public AberturaAndarArenaSupabase iniciarAndarNaRunSupabase(
            UsuarioAutenticadoJwt usuarioAutenticado,
            UUID chaveIdempotenciaRequisicao,
            UUID identificadorTentativaCiclo) {
        exigirIntegracaoSupabaseAtiva();
        Objects.requireNonNull(usuarioAutenticado, "O usuario autenticado eh obrigatorio.");
        Objects.requireNonNull(identificadorTentativaCiclo, "O id da tentativa de ciclo eh obrigatorio.");

        UUID chaveSegura = chaveIdempotenciaRequisicao != null
                ? chaveIdempotenciaRequisicao
                : UUID.randomUUID();
        UUID identificadorJogador = usuarioAutenticado.identificadorUnicoJogador();

        JsonNode respostaInicioBanco = executorComandoBancoJogador.executarComandoIdempotente(
                identificadorJogador,
                chaveSegura,
                "start_floor",
                Map.of("run_id", identificadorTentativaCiclo.toString()));

        UUID identificadorTentativaAndar = UUID.fromString(respostaInicioBanco.path("attempt_id").asString());
        long identificadorDesafioNoBanco = respostaInicioBanco.path("challenge_id").asLong();
        int numeroAndarSorteado = respostaInicioBanco.path("floor").asInt();

        DefinicaoVarianteDesafioBlocos definicaoVariante = repositorioCatalogoBanco.buscarDefinicaoDaTentativa(
                identificadorDesafioNoBanco,
                numeroAndarSorteado);

        // msm attempt_id sempre recria exatamente os msm blocos/valores caso o jogador de F5
        InstanciaDesafioBlocosPublica desafioPublicoEmbaralhado = geradorInstanciaDesafioBlocos
                .gerarInstanciaParaTentativa(definicaoVariante, identificadorTentativaAndar)
                .visaoPublicaParaArena();

        List<RegistroInimigoAndar> inimigosDoAndar =
                repositorioCatalogoBanco.listarInimigosPorAndar(numeroAndarSorteado);

        RegistroTentativaCiclo estadoRunAtual = repositorioPerfilEProgresso
                .buscarTentativaCicloPorId(identificadorJogador, identificadorTentativaCiclo)
                .orElseThrow(() -> new IllegalStateException("Estado da tentativa de ciclo indisponivel."));

        return new AberturaAndarArenaSupabase(
                identificadorTentativaCiclo,
                identificadorTentativaAndar,
                numeroAndarSorteado,
                ehAndarDeChefe(numeroAndarSorteado),
                estadoRunAtual.codigoArmamentoFixo(),
                estadoRunAtual.quantidadeVidasRestantes(),
                estadoRunAtual.quantidadeDicasRestantes(),
                desafioPublicoEmbaralhado,
                inimigosDoAndar);
    }

    /**
     * Valida os blocos enviados pelo jogador fora da transação JDBC e registra atomicamente
     * o resultado da submissão no Supabase via {@code command('submit')}.
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @param chaveIdempotenciaRequisicao chave obrigatória e estável de idempotência
     * @param identificadorTentativaAndar UUID da tentativa de andar ativa
     * @param respostaBlocosJogador blocos escolhidos pelo jogador para cada lacuna
     * @return resultado completo do turno na arena após confirmação do banco
     */
    public ResultadoSubmissaoArenaSupabase submeterBlocosNaTentativaSupabase(
            UsuarioAutenticadoJwt usuarioAutenticado,
            UUID chaveIdempotenciaRequisicao,
            UUID identificadorTentativaAndar,
            RespostaBlocosEnviadaJogador respostaBlocosJogador) {
        return submeterBlocosNaTentativaSupabase(usuarioAutenticado, chaveIdempotenciaRequisicao,
                identificadorTentativaAndar, respostaBlocosJogador, null);
    }

    /**
     * Valida os blocos enviados pelo jogador fora da transação JDBC e registra atomicamente
     * a submissão no Supabase, podendo incluir o intervalo final de estudo na mesma operação.
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @param chaveIdempotenciaRequisicao chave obrigatória e estável de idempotência
     * @param identificadorTentativaAndar UUID da tentativa de andar ativa
     * @param respostaBlocosJogador blocos escolhidos pelo jogador para cada lacuna
     * @param intervaloFinal intervalo opcional de tempo ativo de estudo a consolidar junto ao turno
     * @return resultado completo do turno na arena após confirmação do banco
     */
    public ResultadoSubmissaoArenaSupabase submeterBlocosNaTentativaSupabase(
            UsuarioAutenticadoJwt usuarioAutenticado,
            UUID chaveIdempotenciaRequisicao,
            UUID identificadorTentativaAndar,
            RespostaBlocosEnviadaJogador respostaBlocosJogador,
            MetricasService.DadosEventoTempoEstudo intervaloFinal) {
        exigirIntegracaoSupabaseAtiva();
        Objects.requireNonNull(usuarioAutenticado, "O usuario autenticado eh obrigatorio.");
        Objects.requireNonNull(identificadorTentativaAndar, "O id da tentativa do andar eh obrigatorio.");

        UUID chaveSegura = Objects.requireNonNull(chaveIdempotenciaRequisicao,
                "A submissao exige uma chave de idempotencia estavel.");
        UUID identificadorJogador = usuarioAutenticado.identificadorUnicoJogador();

        RegistroTentativaAndar tentativaAtual = repositorioPerfilEProgresso
                .buscarTentativaAndarPorId(identificadorJogador, identificadorTentativaAndar)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Tentativa de andar nao encontrada para este jogador."));

        RegistroTentativaCiclo runDaTentativa = repositorioPerfilEProgresso
                .buscarTentativaCicloPorId(identificadorJogador, tentativaAtual.identificadorTentativaCiclo())
                .orElseThrow(() -> new IllegalStateException("Tentativa de ciclo associada nao encontrada."));

        DefinicaoVarianteDesafioBlocos definicaoVarianteAtiva = repositorioCatalogoBanco.buscarDefinicaoDaTentativa(
                tentativaAtual.identificadorDesafioNoBanco(),
                tentativaAtual.numeroAndar());

        // roda a validacao fora da transacao pra nn travar o banco qnd tiver mt gente jogando (RNF-09)
        ResultadoValidacaoBlocosJava resultadoValidacao = validacaoJavaService.validarSubmissaoEmBlocos(
                definicaoVarianteAtiva,
                identificadorTentativaAndar,
                runDaTentativa.codigoArmamentoFixo(),
                respostaBlocosJogador);

        // monta payload respeitando o CHECK do banco: error_category obrigatorio sse result = 'INCORRECT'
        Map<String, Object> payloadSubmissaoBanco = new LinkedHashMap<>();
        payloadSubmissaoBanco.put("attempt_id", identificadorTentativaAndar.toString());
        payloadSubmissaoBanco.put("choices", respostaBlocosJogador == null ? Map.of()
                : respostaBlocosJogador.getBlocosEscolhidosPorLacuna());
        payloadSubmissaoBanco.put("validation", resultadoValidacao);
        if (intervaloFinal != null) {
            payloadSubmissaoBanco.put("study_interval", intervaloFinal.paraComandoBanco());
        }
        payloadSubmissaoBanco.put("code", resultadoValidacao.codigoJavaMontadoFinal());
        payloadSubmissaoBanco.put("result", resultadoValidacao.resultadoExecucao().getCodigoPersistidoNoBanco());
        if (resultadoValidacao.resultadoExecucao() == ResultadoExecucaoSubmissao.INCORRETA) {
            CategoriaErro categoriaErro = Objects.requireNonNull(resultadoValidacao.categoriaErroDetectada(),
                    "Submissao incorreta sem categoria de erro.");
            payloadSubmissaoBanco.put("error_category", categoriaErro.name());
        } else {
            payloadSubmissaoBanco.put("error_category", null);
        }
        payloadSubmissaoBanco.put("validator_version", resultadoValidacao.versaoValidadorBlocos());
        payloadSubmissaoBanco.put("execution_time_ms", resultadoValidacao.tempoExecucaoEmMilissegundos());

        JsonNode respostaSubmitBanco = executorComandoBancoJogador.executarComandoIdempotente(
                identificadorJogador,
                chaveSegura,
                "submit",
                payloadSubmissaoBanco);

        ResultadoValidacaoBlocosJava validacaoConfirmada = executorComandoBancoJogador
                .lerValidacaoConfirmada(respostaSubmitBanco);
        UUID identificadorSubmissaoCriada = UUID.fromString(respostaSubmitBanco.required("submission_id").asString());
        String statusRunAtualizado = respostaSubmitBanco.required("status").asString();
        int andarAtualizadoNaRun = respostaSubmitBanco.required("floor").asInt();
        int vidasRestantes = respostaSubmitBanco.required("lives").asInt();
        int dicasRestantes = respostaSubmitBanco.required("hints").asInt();
        int maiorCicloAposSubmissao = respostaSubmitBanco.required("highest_unlocked_cycle").asInt();
        boolean venceuChefe = validacaoConfirmada.submissaoFoiAprovada() && ehAndarDeChefe(tentativaAtual.numeroAndar());
        boolean desbloqueouNovoCheckpoint = respostaSubmitBanco.required("checkpoint_unlocked").asBoolean();
        boolean tentativaCicloDerrotada = "DEFEATED".equalsIgnoreCase(statusRunAtualizado);
        boolean dicaDisponivelParaSubmissao =
                validacaoConfirmada.resultadoExecucao() == ResultadoExecucaoSubmissao.INCORRETA
                        && !tentativaCicloDerrotada
                        && dicasRestantes > 0;

        int andarMaiorCheckpoint = CheckpointService.calcularAndarCheckpointDoCiclo(maiorCicloAposSubmissao);

        return new ResultadoSubmissaoArenaSupabase(
                identificadorSubmissaoCriada,
                identificadorTentativaAndar,
                runDaTentativa.identificadorTentativaCiclo(),
                validacaoConfirmada.resultadoExecucao(),
                validacaoConfirmada.categoriaErroDetectada(),
                validacaoConfirmada.codigoJavaMontadoFinal(),
                validacaoConfirmada.acoesHeroiNaArena(),
                statusRunAtualizado,
                andarAtualizadoNaRun,
                vidasRestantes,
                dicasRestantes,
                maiorCicloAposSubmissao,
                andarMaiorCheckpoint,
                CheckpointService.calcularAndarCheckpointDoCiclo(runDaTentativa.numeroCiclo()),
                validacaoConfirmada.resultadoExecucao() == ResultadoExecucaoSubmissao.INCORRETA,
                venceuChefe,
                desbloqueouNovoCheckpoint,
                venceuChefe,
                tentativaCicloDerrotada,
                dicaDisponivelParaSubmissao,
                validacaoConfirmada.mensagemFeedbackPedagogico());
    }

    // === Metodos puros do motor de blocos (uteis pra simulacao e testes unitarios sem banco) ===

    /**
     * Sorteia uma variante diferente da anterior para o andar informado e gera os blocos embaralhados
     * sem depender de conexão com o banco (útil para simulações e testes unitários).
     *
     * @param numeroAndarNaTorre número do andar na torre (maior que zero)
     * @param historicoChavesVariantesVistasNoAndar histórico cronológico de chaves já vistas neste andar
     * @param identificadorTentativaAndar UUID opcional usado como semente determinística
     * @return estrutura com variante sorteada, visão pública embaralhada e indicador de chefe
     */
    public AberturaAndarBlocos iniciarAndarComSorteioBlocos(
            int numeroAndarNaTorre,
            List<String> historicoChavesVariantesVistasNoAndar,
            UUID identificadorTentativaAndar) {
        if (numeroAndarNaTorre <= 0) {
            throw new IllegalArgumentException("Numero do andar precisa ser maior que zero.");
        }
        UUID tentativaEmUso = identificadorTentativaAndar != null
                ? identificadorTentativaAndar
                : UUID.randomUUID();

        List<DefinicaoVarianteDesafioBlocos> variantesDoAndar =
                provedorCatalogoDesafiosBlocos.listarVariantesAtivasPorAndar(numeroAndarNaTorre);

        DefinicaoVarianteDesafioBlocos varianteSorteada = sorteadorVarianteDesafioService
                .sortearProximaVarianteDoAndar(variantesDoAndar, historicoChavesVariantesVistasNoAndar);

        InstanciaDesafioBlocosPublica desafioPublicoEmbaralhado = geradorInstanciaDesafioBlocos
                .gerarInstanciaParaTentativa(varianteSorteada, tentativaEmUso)
                .visaoPublicaParaArena();

        return new AberturaAndarBlocos(
                varianteSorteada,
                desafioPublicoEmbaralhado,
                ehAndarDeChefe(numeroAndarNaTorre));
    }

    /**
     * Avalia uma submissão de blocos em memória, calculando avanço de andar, desbloqueio de checkpoint,
     * perda de vida e derrota sem reinício automático.
     *
     * @param definicaoVarianteAtiva definição completa da variante ativa no andar
     * @param identificadorTentativaAndar UUID da tentativa de andar usado como semente
     * @param codigoArmamentoDaRun código do armamento fixado para a tentativa de ciclo
     * @param respostaBlocosJogador blocos enviados pelo jogador
     * @param quantidadeVidasAtuaisNaRun quantidade de vidas antes do turno (deve ser positiva)
     * @param maiorCicloJaDesbloqueado maior ciclo previamente desbloqueado pelo jogador
     * @return resultado completo do turno processado em memória
     */
    public ResultadoTurnoBlocos processarSubmissaoBlocos(
            DefinicaoVarianteDesafioBlocos definicaoVarianteAtiva,
            UUID identificadorTentativaAndar,
            String codigoArmamentoDaRun,
            RespostaBlocosEnviadaJogador respostaBlocosJogador,
            int quantidadeVidasAtuaisNaRun,
            int maiorCicloJaDesbloqueado) {
        Objects.requireNonNull(definicaoVarianteAtiva, "A variante ativa do andar eh obrigatoria.");
        Objects.requireNonNull(identificadorTentativaAndar, "O id da tentativa do andar eh obrigatorio.");

        if (quantidadeVidasAtuaisNaRun <= 0) {
            throw new IllegalStateException("A tentativa de ciclo ja esta sem vidas e precisa ser reiniciada no checkpoint.");
        }

        // valida fora de qualquer lock de banco (RNF-09 e plano §5)
        ResultadoValidacaoBlocosJava resultadoValidacao = validacaoJavaService.validarSubmissaoEmBlocos(
                definicaoVarianteAtiva,
                identificadorTentativaAndar,
                codigoArmamentoDaRun,
                respostaBlocosJogador);

        SubmissaoCodigo submissaoRegistrada = validacaoJavaService.converterParaSubmissaoCodigo(
                identificadorTentativaAndar,
                definicaoVarianteAtiva.identificadorDesafioNoBanco(),
                respostaBlocosJogador,
                resultadoValidacao);

        int numeroAndarAtual = definicaoVarianteAtiva.numeroAndarNaTorre();
        int numeroCicloAtual = ((numeroAndarAtual - 1) / QUANTIDADE_ANDARES_POR_CICLO) + 1;
        int andarCheckpointDoCicloAtual = ((numeroCicloAtual - 1) * QUANTIDADE_ANDARES_POR_CICLO) + 1;

        if (resultadoValidacao.resultadoExecucao() == ResultadoExecucaoSubmissao.ERRO_TECNICO) {
            // falha tecnica nn tira vida nem muda estado do andar
            return new ResultadoTurnoBlocos(
                    ResultadoExecucaoSubmissao.ERRO_TECNICO,
                    submissaoRegistrada,
                    resultadoValidacao.acoesHeroiNaArena(),
                    null,
                    quantidadeVidasAtuaisNaRun,
                    numeroAndarAtual,
                    maiorCicloJaDesbloqueado,
                    andarCheckpointDoCicloAtual,
                    false,
                    false,
                    false,
                    false,
                    resultadoValidacao.mensagemFeedbackPedagogico());
        }

        if (resultadoValidacao.submissaoFoiAprovada()) {
            boolean concluiuChefe = ehAndarDeChefe(numeroAndarAtual);
            if (concluiuChefe) {
                // garante q o checkpoint n vai voltar pra tras qnd o jogador rejogar ciclo antigo (RF-10 e RF-12)
                int novoMaiorCiclo = Math.max(maiorCicloJaDesbloqueado, numeroCicloAtual + 1);
                boolean desbloqueouNovoCheckpoint = novoMaiorCiclo > maiorCicloJaDesbloqueado;
                // checkpoint eh sempre 11, 21, 31... e nunca 10, 20, 30
                int proximoAndarCheckpoint = (numeroCicloAtual * QUANTIDADE_ANDARES_POR_CICLO) + 1;

                return new ResultadoTurnoBlocos(
                        ResultadoExecucaoSubmissao.CORRETA,
                        submissaoRegistrada,
                        resultadoValidacao.acoesHeroiNaArena(),
                        null,
                        quantidadeVidasAtuaisNaRun,
                        numeroAndarAtual,
                        novoMaiorCiclo,
                        proximoAndarCheckpoint,
                        true,
                        desbloqueouNovoCheckpoint,
                        true,
                        false,
                        "Chefe derrotado! Checkpoint do andar " + proximoAndarCheckpoint
                                + " liberado com 3 vidas e 3 dicas para o proximo ciclo.");
            }

            return new ResultadoTurnoBlocos(
                    ResultadoExecucaoSubmissao.CORRETA,
                    submissaoRegistrada,
                    resultadoValidacao.acoesHeroiNaArena(),
                    null,
                    quantidadeVidasAtuaisNaRun,
                    numeroAndarAtual + 1,
                    maiorCicloJaDesbloqueado,
                    andarCheckpointDoCicloAtual,
                    false,
                    false,
                    false,
                    false,
                    resultadoValidacao.mensagemFeedbackPedagogico());
        }

        // resposta incorreta: tira 1 vida e habilita dica pra categoria de erro detectada
        int vidasRestantesAposErro = Math.max(0, quantidadeVidasAtuaisNaRun - 1);
        boolean tentativaCicloDerrotada = vidasRestantesAposErro == 0;

        String mensagemErro = tentativaCicloDerrotada
                ? "Sem vidas restantes. Tentativa encerrada; reinicie no checkpoint do andar " + andarCheckpointDoCicloAtual + "."
                : resultadoValidacao.mensagemFeedbackPedagogico() + " Voce perdeu 1 vida.";

        return new ResultadoTurnoBlocos(
                ResultadoExecucaoSubmissao.INCORRETA,
                submissaoRegistrada,
                List.of(),
                resultadoValidacao.categoriaErroDetectada(),
                vidasRestantesAposErro,
                numeroAndarAtual,
                maiorCicloJaDesbloqueado,
                andarCheckpointDoCicloAtual,
                false,
                false,
                false,
                tentativaCicloDerrotada,
                mensagemErro);
    }

    /**
     * Verifica se o número de andar corresponde a um confronto de chefe (múltiplos de 10).
     *
     * @param numeroAndarNaTorre número do andar na torre
     * @return {@code true} se o andar for um andar de chefe
     */
    public boolean ehAndarDeChefe(int numeroAndarNaTorre) {
        return numeroAndarNaTorre > 0 && numeroAndarNaTorre % QUANTIDADE_ANDARES_POR_CICLO == 0;
    }

    private void exigirIntegracaoSupabaseAtiva() {
        if (executorComandoBancoJogador == null
                || repositorioCatalogoBanco == null
                || repositorioPerfilEProgresso == null) {
            throw new IllegalStateException("Dependencias do Supabase nao injetadas no CombateService.");
        }
    }

    /**
     * Payload público de abertura de um andar na arena integrado ao Supabase.
     *
     * @param identificadorTentativaCiclo UUID da tentativa de ciclo
     * @param identificadorTentativaAndar UUID da tentativa de andar criada ou recuperada
     * @param numeroAndarNaTorre número do andar sorteado
     * @param andarDeChefe indica se o andar é de chefe
     * @param codigoArmamentoFixoDaRun código do armamento travado na run
     * @param quantidadeVidasRestantes saldo atual de vidas na run
     * @param quantidadeDicasRestantes saldo atual de dicas na run
     * @param desafioPublicoEmbaralhado desafio público com blocos embaralhados sem gabarito
     * @param inimigosDoAndar lista de inimigos presentes na arena deste andar
     */
    public record AberturaAndarArenaSupabase(
            UUID identificadorTentativaCiclo,
            UUID identificadorTentativaAndar,
            int numeroAndarNaTorre,
            boolean andarDeChefe,
            String codigoArmamentoFixoDaRun,
            int quantidadeVidasRestantes,
            int quantidadeDicasRestantes,
            InstanciaDesafioBlocosPublica desafioPublicoEmbaralhado,
            List<RegistroInimigoAndar> inimigosDoAndar) {
    }

    /**
     * Resultado consolidado de uma submissão de blocos confirmada pelo Supabase.
     *
     * @param identificadorSubmissaoCriada UUID da submissão persistida
     * @param identificadorTentativaAndar UUID da tentativa de andar avaliada
     * @param identificadorTentativaCiclo UUID da tentativa de ciclo pai
     * @param resultadoExecucao resultado da validação ({@code CORRETA}, {@code INCORRETA} ou {@code ERRO_TECNICO})
     * @param categoriaErroDetectada categoria pedagógica do erro quando incorreta (ou {@code null})
     * @param codigoJavaMontadoFinal código Java final montado com os blocos escolhidos
     * @param acoesHeroiNaArena sequência de ações visuais executadas pelo herói na arena
     * @param statusRunAtualizado status atualizado da tentativa de ciclo após o turno
     * @param proximoAndarDaRun número do andar seguinte ou mantido na run
     * @param quantidadeVidasRestantes vidas restantes após o turno
     * @param quantidadeDicasRestantes dicas restantes após o turno
     * @param maiorCicloDesbloqueado maior ciclo desbloqueado após o turno
     * @param andarMaiorCheckpoint andar do maior checkpoint desbloqueado
     * @param andarCheckpointDeReinicio andar de checkpoint para reinício do ciclo atual
     * @param inimigoContraAtacou indica se o inimigo aplicou contra-ataque por resposta incorreta
     * @param venceuChefeDoCiclo indica se o jogador derrotou o chefe do ciclo
     * @param desbloqueouNovoCheckpoint indica se um novo checkpoint permanente foi liberado
     * @param recursosRestauradosNoProximoCiclo indica se vidas e dicas serão restauradas no próximo ciclo
     * @param tentativaCicloDerrotada indica se as vidas chegaram a zero encerrando a run
     * @param dicaDisponivelParaSubmissao indica se há dica pedagógica elegível para esta submissão
     * @param mensagemFeedback mensagem de retorno pedagógico para exibição ao jogador
     */
    public record ResultadoSubmissaoArenaSupabase(
            UUID identificadorSubmissaoCriada,
            UUID identificadorTentativaAndar,
            UUID identificadorTentativaCiclo,
            ResultadoExecucaoSubmissao resultadoExecucao,
            CategoriaErro categoriaErroDetectada,
            String codigoJavaMontadoFinal,
            List<AcaoHeroi> acoesHeroiNaArena,
            String statusRunAtualizado,
            int proximoAndarDaRun,
            int quantidadeVidasRestantes,
            int quantidadeDicasRestantes,
            int maiorCicloDesbloqueado,
            int andarMaiorCheckpoint,
            int andarCheckpointDeReinicio,
            boolean inimigoContraAtacou,
            boolean venceuChefeDoCiclo,
            boolean desbloqueouNovoCheckpoint,
            boolean recursosRestauradosNoProximoCiclo,
            boolean tentativaCicloDerrotada,
            boolean dicaDisponivelParaSubmissao,
            String mensagemFeedback) {
    }

    /**
     * Resultado de abertura de andar em memória utilizado pelo motor puro de blocos.
     *
     * @param definicaoVarianteInterna definição interna completa da variante sorteada
     * @param desafioPublicoParaArena visão pública embaralhada do desafio
     * @param andarDeChefe indica se o andar corresponde a um chefe
     */
    public record AberturaAndarBlocos(
            DefinicaoVarianteDesafioBlocos definicaoVarianteInterna,
            InstanciaDesafioBlocosPublica desafioPublicoParaArena,
            boolean andarDeChefe) {
    }

    /**
     * Resultado de turno processado em memória pelo motor puro de blocos.
     *
     * @param resultadoExecucao resultado da validação da submissão
     * @param submissaoRegistrada objeto de submissão gerado para auditoria/testes
     * @param acoesHeroiNaArena sequência de ações executadas pelo herói na arena
     * @param categoriaErroDetectada categoria pedagógica de erro quando houver falha
     * @param quantidadeVidasRestantes saldo de vidas após o turno
     * @param proximoAndarDaRun próximo andar calculado
     * @param maiorCicloDesbloqueado maior ciclo desbloqueado após o turno
     * @param andarCheckpointReferencia andar de checkpoint de referência
     * @param cicloConcluidoComVitoria indica vitória sobre o chefe e conclusão do ciclo
     * @param novoCheckpointDesbloqueado indica desbloqueio inédito do próximo checkpoint
     * @param recursosRestauradosNoProximoCiclo indica restauração de vidas e dicas para o próximo ciclo
     * @param tentativaCicloDerrotada indica encerramento por falta de vidas
     * @param mensagemFeedback mensagem pedagógica destinada ao jogador
     */
    public record ResultadoTurnoBlocos(
            ResultadoExecucaoSubmissao resultadoExecucao,
            SubmissaoCodigo submissaoRegistrada,
            List<AcaoHeroi> acoesHeroiNaArena,
            CategoriaErro categoriaErroDetectada,
            int quantidadeVidasRestantes,
            int proximoAndarDaRun,
            int maiorCicloDesbloqueado,
            int andarCheckpointReferencia,
            boolean cicloConcluidoComVitoria,
            boolean novoCheckpointDesbloqueado,
            boolean recursosRestauradosNoProximoCiclo,
            boolean tentativaCicloDerrotada,
            String mensagemFeedback) {
    }
}
