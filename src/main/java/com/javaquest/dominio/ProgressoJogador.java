package com.javaquest.dominio;

/**
 * Entidade de domínio que controla o andamento da jornada do jogador na torre,
 * gerenciando andar atual, checkpoint ativo, vidas restantes, dicas disponíveis e bloqueio de troca de arma.
 */
public class ProgressoJogador {
    /** Quantidade máxima padrão de vidas disponíveis no início de cada ciclo. */
    public static final int MAX_VIDAS = 3;
    /** Quantidade máxima padrão de dicas pedagógicas disponíveis no início de cada ciclo. */
    public static final int MAX_DICAS = 3;

    private Integer andarAtual;
    private Integer checkpointAtual;
    private Integer vidasRestantes;
    private Integer dicasRestantes;
    private boolean andarEmAndamento;
    private Desafio desafioAtual;
    private Desafio desafioAnterior;

    /**
     * Inicializa o progresso no andar 1 e checkpoint 1 com recursos completos (3 vidas e 3 dicas).
     */
    public ProgressoJogador() {
        this.andarAtual = 1;
        this.checkpointAtual = 1;
        this.vidasRestantes = MAX_VIDAS;
        this.dicasRestantes = MAX_DICAS;
        this.andarEmAndamento = false;
    }

    /**
     * Decrementa em 1 o saldo de vidas do jogador, respeitando o limite mínimo de zero.
     */
    public void consumirVida() {
        if (this.vidasRestantes != null && this.vidasRestantes > 0) {
            this.vidasRestantes -= 1;
        }
    }

    /**
     * Decrementa em 1 o saldo de dicas pedagógicas do jogador, respeitando o limite mínimo de zero.
     */
    public void consumirDica() {
        if (this.dicasRestantes != null && this.dicasRestantes > 0) {
            this.dicasRestantes -= 1;
        }
    }

    /**
     * Verifica se o jogador ainda possui ao menos uma dica disponível no ciclo atual.
     *
     * @return {@code true} se houver saldo positivo de dicas
     */
    public boolean temDicaDisponivel() {
        return this.dicasRestantes != null && this.dicasRestantes > 0;
    }

    /**
     * Avança o jogador para o próximo andar da torre e libera o estado de andar em andamento.
     */
    public void avancarAndar() {
        if (this.andarAtual == null) {
            this.andarAtual = 1;
        }
        this.andarAtual += 1;
        this.andarEmAndamento = false;
    }

    /**
     * Reinicia a posição do jogador no último checkpoint desbloqueado, restaurando vidas e dicas.
     */
    public void reiniciarNoUltimoCheckpoint() {
        this.andarAtual = this.checkpointAtual != null ? this.checkpointAtual : 1;
        this.vidasRestantes = MAX_VIDAS;
        this.dicasRestantes = MAX_DICAS;
        this.andarEmAndamento = false;
    }

    /**
     * Restaura os saldos de vidas e dicas aos seus valores máximos ({@value #MAX_VIDAS} e {@value #MAX_DICAS}).
     */
    public void restaurarRecursos() {
        this.vidasRestantes = MAX_VIDAS;
        this.dicasRestantes = MAX_DICAS;
    }

    /**
     * Indica se o jogador pode trocar de armamento no momento (permitido apenas fora de um andar ativo).
     *
     * @return {@code true} se não houver andar em andamento
     */
    public boolean podeTrocarArmamento() {
        return !this.andarEmAndamento;
    }

    /**
     * Retorna o número do andar atual do jogador.
     *
     * @return número do andar atual
     */
    public Integer getAndarAtual() {
        return andarAtual;
    }

    /**
     * Define o número do andar atual do jogador.
     *
     * @param andarAtual número do andar atual
     */
    public void setAndarAtual(Integer andarAtual) {
        this.andarAtual = andarAtual;
    }

    /**
     * Retorna o número do andar do checkpoint atual.
     *
     * @return número do andar de checkpoint
     */
    public Integer getCheckpointAtual() {
        return checkpointAtual;
    }

    /**
     * Define o número do andar do checkpoint atual.
     *
     * @param checkpointAtual número do andar de checkpoint
     */
    public void setCheckpointAtual(Integer checkpointAtual) {
        this.checkpointAtual = checkpointAtual;
    }

    /**
     * Retorna o saldo de vidas restantes na tentativa.
     *
     * @return quantidade de vidas restantes
     */
    public Integer getVidasRestantes() {
        return vidasRestantes;
    }

    /**
     * Define o saldo de vidas restantes na tentativa.
     *
     * @param vidasRestantes quantidade de vidas restantes
     */
    public void setVidasRestantes(Integer vidasRestantes) {
        this.vidasRestantes = vidasRestantes;
    }

    /**
     * Retorna o saldo de dicas restantes na tentativa.
     *
     * @return quantidade de dicas restantes
     */
    public Integer getDicasRestantes() {
        return dicasRestantes;
    }

    /**
     * Define o saldo de dicas restantes na tentativa.
     *
     * @param dicasRestantes quantidade de dicas restantes
     */
    public void setDicasRestantes(Integer dicasRestantes) {
        this.dicasRestantes = dicasRestantes;
    }

    /**
     * Indica se há um andar atualmente em combate.
     *
     * @return {@code true} se um andar estiver em andamento
     */
    public boolean isAndarEmAndamento() {
        return andarEmAndamento;
    }

    /**
     * Define se há um andar atualmente em combate.
     *
     * @param andarEmAndamento indicador de andar em andamento
     */
    public void setAndarEmAndamento(boolean andarEmAndamento) {
        this.andarEmAndamento = andarEmAndamento;
    }

    /**
     * Retorna o desafio atualmente ativo no andar.
     *
     * @return desafio atual
     */
    public Desafio getDesafioAtual() {
        return desafioAtual;
    }

    /**
     * Define o desafio atualmente ativo no andar.
     *
     * @param desafioAtual desafio atual
     */
    public void setDesafioAtual(Desafio desafioAtual) {
        this.desafioAtual = desafioAtual;
    }

    /**
     * Retorna o último desafio enfrentado anteriormente.
     *
     * @return desafio anterior
     */
    public Desafio getDesafioAnterior() {
        return desafioAnterior;
    }

    /**
     * Define o último desafio enfrentado anteriormente.
     *
     * @param desafioAnterior desafio anterior
     */
    public void setDesafioAnterior(Desafio desafioAnterior) {
        this.desafioAnterior = desafioAnterior;
    }
}