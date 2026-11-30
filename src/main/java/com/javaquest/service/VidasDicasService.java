package com.javaquest.service;

import com.javaquest.repository.ExecutorComandoBancoJogador;
import com.javaquest.seguranca.UsuarioAutenticadoJwt;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

/**
 * Serviço responsável pela entrega controlada de dicas pedagógicas vinculadas exclusivamente
 * a submissões incorretas ativas, mantendo categoria de erro e limite de 3 dicas sob autoridade
 * do servidor/banco (RF-14 e RNF-11).
 */
@Service
public class VidasDicasService {

    private final ExecutorComandoBancoJogador executorComandoBancoJogador;

    /**
     * Inicializa o serviço de dicas com o executor transacional de comandos do Supabase.
     *
     * @param executorComandoBancoJogador executor transacional com aplicação de RLS e idempotência
     */
    public VidasDicasService(
            ExecutorComandoBancoJogador executorComandoBancoJogador) {
        this.executorComandoBancoJogador = Objects.requireNonNull(executorComandoBancoJogador);
    }

    /**
     * Solicita uma dica pedagógica para uma submissão incorreta específica via {@code command('hint')}.
     * Em caso de retentativa de rede com a mesma chave de idempotência, devolve a mesma dica sem consumir
     * novo saldo do ciclo.
     *
     * @param usuarioAutenticado jogador autenticado pelo token JWT
     * @param chaveIdempotenciaRequisicao chave opcional de idempotência
     * @param identificadorSubmissaoIncorreta UUID da submissão incorreta elegível
     * @return texto da dica pedagógica liberada e quantidade atualizada de dicas restantes
     */
    public ResultadoEntregaDicaPedagogica solicitarDicaParaSubmissaoIncorreta(
            UsuarioAutenticadoJwt usuarioAutenticado,
            UUID chaveIdempotenciaRequisicao,
            UUID identificadorSubmissaoIncorreta) {
        Objects.requireNonNull(usuarioAutenticado, "O usuario autenticado eh obrigatorio.");
        Objects.requireNonNull(identificadorSubmissaoIncorreta, "O id da submissao incorreta eh obrigatorio.");

        UUID chaveSegura = chaveIdempotenciaRequisicao != null
                ? chaveIdempotenciaRequisicao
                : UUID.randomUUID();
        UUID identificadorJogador = usuarioAutenticado.identificadorUnicoJogador();

        // se o front mandar dnv por queda de rede, o banco devolve a msm dica sem gastar outra
        JsonNode respostaBanco = executorComandoBancoJogador.executarComandoIdempotente(
                identificadorJogador,
                chaveSegura,
                "hint",
                Map.of("submission_id", identificadorSubmissaoIncorreta.toString()));

        String textoDicaPedagogica = respostaBanco.path("hint").asString();
        if (textoDicaPedagogica == null || textoDicaPedagogica.isBlank()) {
            throw new IllegalStateException("Dica pedagogica nao retornada pelo banco para esta submissao.");
        }

        int dicasRestantesAtualizadas = respostaBanco.required("hints").asInt();
        UUID identificadorCicloOrigem = UUID.fromString(respostaBanco.required("run_id").asString());

        return new ResultadoEntregaDicaPedagogica(
                identificadorSubmissaoIncorreta,
                identificadorCicloOrigem,
                textoDicaPedagogica,
                dicasRestantesAtualizadas);
    }

    /**
     * Resultado da liberação de uma dica pedagógica para uma submissão incorreta.
     *
     * @param identificadorSubmissaoOrigem UUID da submissão incorreta que originou a dica
     * @param identificadorTentativaCicloOrigem UUID da tentativa de ciclo associada
     * @param textoDicaPedagogica texto explicativo exibido ao jogador
     * @param quantidadeDicasRestantesNaRun saldo de dicas restantes na run após o consumo
     */
    public record ResultadoEntregaDicaPedagogica(
            UUID identificadorSubmissaoOrigem,
            UUID identificadorTentativaCicloOrigem,
            String textoDicaPedagogica,
            int quantidadeDicasRestantesNaRun) {
    }
}
