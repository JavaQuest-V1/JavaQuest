package com.javaquest.seguranca;

import com.javaquest.excecao.ExcecaoLimiteTaxaExcedido;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Controlador de limite de taxa (rate limiter) em janela deslizante de 60 segundos
 * para impedir spam em submissões de código e solicitações de dicas (RNF-14).
 */
@Component
public class ControladorLimiteTaxaRequisicoes {

    private static final long JANELA_LIMITE_SEGUNDOS = 60L;

    private final int maximoSubmissoesPorMinuto;
    private final int maximoDicasPorMinuto;
    private final ConcurrentHashMap<String, Deque<Instant>> historicoRequisicoesPorChave = new ConcurrentHashMap<>();

    /**
     * Inicializa o controlador com os limites máximos configurados para submissões e dicas por minuto.
     *
     * @param maximoSubmissoesPorMinuto limite máximo de submissões por jogador em 60 segundos
     * @param maximoDicasPorMinuto limite máximo de solicitações de dica por jogador em 60 segundos
     */
    public ControladorLimiteTaxaRequisicoes(
            @Value("${javaquest.limite-taxa.maximo-submissoes-por-minuto:30}") int maximoSubmissoesPorMinuto,
            @Value("${javaquest.limite-taxa.maximo-dicas-por-minuto:20}") int maximoDicasPorMinuto) {
        this.maximoSubmissoesPorMinuto = Math.max(1, maximoSubmissoesPorMinuto);
        this.maximoDicasPorMinuto = Math.max(1, maximoDicasPorMinuto);
    }

    /**
     * Valida se o jogador ainda está dentro do limite por minuto para submissões de código.
     *
     * @param identificadorUnicoJogador UUID do jogador autenticado
     * @throws ExcecaoLimiteTaxaExcedido se o limite por minuto tiver sido atingido
     */
    public void validarLimiteSubmissaoCodigo(UUID identificadorUnicoJogador) {
        validarLimite(identificadorUnicoJogador, "SUBMISSAO", maximoSubmissoesPorMinuto);
    }

    /**
     * Valida se o jogador ainda está dentro do limite por minuto para solicitações de dica.
     *
     * @param identificadorUnicoJogador UUID do jogador autenticado
     * @throws ExcecaoLimiteTaxaExcedido se o limite por minuto tiver sido atingido
     */
    public void validarLimiteSolicitacaoDica(UUID identificadorUnicoJogador) {
        validarLimite(identificadorUnicoJogador, "DICA", maximoDicasPorMinuto);
    }

    private void validarLimite(UUID identificadorUnicoJogador, String nomeOperacao, int limitePorMinuto) {
        String chaveBalde = identificadorUnicoJogador + ":" + nomeOperacao;
        Instant instanteAtual = Instant.now();
        Instant corteJanela = instanteAtual.minusSeconds(JANELA_LIMITE_SEGUNDOS);

        Deque<Instant> filaInstantes = historicoRequisicoesPorChave.computeIfAbsent(chaveBalde, k -> new ArrayDeque<>());
        synchronized (filaInstantes) {
            while (!filaInstantes.isEmpty() && filaInstantes.peekFirst().isBefore(corteJanela)) {
                filaInstantes.pollFirst();
            }

            if (filaInstantes.size() >= limitePorMinuto) {
                Instant maisAntigoNaJanela = filaInstantes.peekFirst();
                long segundosRestantes = Math.max(
                        1L,
                        JANELA_LIMITE_SEGUNDOS - (instanteAtual.getEpochSecond() - maisAntigoNaJanela.getEpochSecond()));
                throw new ExcecaoLimiteTaxaExcedido(
                        "Limite de requisicoes por minuto atingido para " + nomeOperacao.toLowerCase() + ". Tente novamente em breve.",
                        segundosRestantes);
            }

            filaInstantes.addLast(instanteAtual);
        }
    }
}
