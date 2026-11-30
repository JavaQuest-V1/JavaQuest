package com.javaquest.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Entidade de domínio que armazena todos os dados de uma submissão de código montado por blocos,
 * incluindo escolhas por lacuna, resultado da validação, categoria de erro, tempo de execução e ações do herói.
 */
public class SubmissaoCodigo {
    private UUID identificadorSubmissao;
    private UUID identificadorTentativaAndar;
    private Long identificadorDesafioNoBanco;
    private Map<String, String> blocosEscolhidosPorLacuna = new LinkedHashMap<>();
    private String codigoJava;
    private boolean sintaxeValida;
    private boolean objetivoAtingido;
    private boolean ehCorreta;
    private ResultadoExecucaoSubmissao resultadoExecucao;
    private CategoriaErro categoriaErroDetectada;
    private String versaoValidador;
    private long tempoExecucaoEmMilissegundos;
    private List<AcaoHeroi> acoes = new ArrayList<>();

    /**
     * Construtor padrão sem argumentos.
     */
    public SubmissaoCodigo() {
    }

    /**
     * Cria uma submissão inicializada com o código Java montado.
     *
     * @param codigoJava código Java resultante da montagem de blocos
     */
    public SubmissaoCodigo(String codigoJava) {
        this.codigoJava = codigoJava;
    }

    /**
     * Retorna uma visão imutável das ações do herói associadas a esta submissão.
     *
     * @return lista imutável de {@link AcaoHeroi}
     */
    public List<AcaoHeroi> converterEmAcoes() {
        return Collections.unmodifiableList(acoes);
    }

    /**
     * Retorna o UUID único da submissão.
     *
     * @return identificador da submissão
     */
    public UUID getIdentificadorSubmissao() {
        return identificadorSubmissao;
    }

    /**
     * Define o UUID único da submissão.
     *
     * @param identificadorSubmissao identificador da submissão
     */
    public void setIdentificadorSubmissao(UUID identificadorSubmissao) {
        this.identificadorSubmissao = identificadorSubmissao;
    }

    /**
     * Retorna o UUID da tentativa de andar vinculada à submissão.
     *
     * @return identificador da tentativa de andar
     */
    public UUID getIdentificadorTentativaAndar() {
        return identificadorTentativaAndar;
    }

    /**
     * Define o UUID da tentativa de andar vinculada à submissão.
     *
     * @param identificadorTentativaAndar identificador da tentativa de andar
     */
    public void setIdentificadorTentativaAndar(UUID identificadorTentativaAndar) {
        this.identificadorTentativaAndar = identificadorTentativaAndar;
    }

    /**
     * Retorna o identificador do desafio no banco/catálogo.
     *
     * @return identificador do desafio
     */
    public Long getIdentificadorDesafioNoBanco() {
        return identificadorDesafioNoBanco;
    }

    /**
     * Define o identificador do desafio no banco/catálogo.
     *
     * @param identificadorDesafioNoBanco identificador do desafio
     */
    public void setIdentificadorDesafioNoBanco(Long identificadorDesafioNoBanco) {
        this.identificadorDesafioNoBanco = identificadorDesafioNoBanco;
    }

    /**
     * Retorna o mapa imutável de blocos selecionados pelo jogador por lacuna.
     *
     * @return mapa não modificável de escolhas por lacuna
     */
    public Map<String, String> getBlocosEscolhidosPorLacuna() {
        return Collections.unmodifiableMap(blocosEscolhidosPorLacuna);
    }

    /**
     * Define o mapa de blocos selecionados por lacuna realizando cópia defensiva.
     *
     * @param blocosEscolhidosPorLacuna mapa de escolhas por lacuna
     */
    public void setBlocosEscolhidosPorLacuna(Map<String, String> blocosEscolhidosPorLacuna) {
        this.blocosEscolhidosPorLacuna = blocosEscolhidosPorLacuna != null
                ? new LinkedHashMap<>(blocosEscolhidosPorLacuna)
                : new LinkedHashMap<>();
    }

    /**
     * Retorna o código Java final montado pela submissão.
     *
     * @return código Java montado
     */
    public String getCodigoJava() {
        return codigoJava;
    }

    /**
     * Define o código Java final montado pela submissão.
     *
     * @param codigoJava código Java montado
     */
    public void setCodigoJava(String codigoJava) {
        this.codigoJava = codigoJava;
    }

    /**
     * Indica se a sintaxe da submissão foi considerada válida.
     *
     * @return {@code true} se não houve erro de sintaxe
     */
    public boolean isSintaxeValida() {
        return sintaxeValida;
    }

    /**
     * Define se a sintaxe da submissão foi considerada válida.
     *
     * @param sintaxeValida indicador de sintaxe válida
     */
    public void setSintaxeValida(boolean sintaxeValida) {
        this.sintaxeValida = sintaxeValida;
    }

    /**
     * Indica se o objetivo pedagógico do andar foi atingido.
     *
     * @return {@code true} se o objetivo foi atingido
     */
    public boolean isObjetivoAtingido() {
        return objetivoAtingido;
    }

    /**
     * Define se o objetivo pedagógico do andar foi atingido.
     *
     * @param objetivoAtingido indicador de objetivo atingido
     */
    public void setObjetivoAtingido(boolean objetivoAtingido) {
        this.objetivoAtingido = objetivoAtingido;
    }

    /**
     * Indica se a submissão foi aprovada como correta.
     *
     * @return {@code true} se a submissão foi correta
     */
    public boolean isEhCorreta() {
        return ehCorreta;
    }

    /**
     * Define se a submissão foi aprovada como correta.
     *
     * @param ehCorreta indicador de aprovação
     */
    public void setEhCorreta(boolean ehCorreta) {
        this.ehCorreta = ehCorreta;
    }

    /**
     * Retorna o desfecho da execução da submissão.
     *
     * @return resultado da execução
     */
    public ResultadoExecucaoSubmissao getResultadoExecucao() {
        return resultadoExecucao;
    }

    /**
     * Define o desfecho da execução da submissão.
     *
     * @param resultadoExecucao resultado da execução
     */
    public void setResultadoExecucao(ResultadoExecucaoSubmissao resultadoExecucao) {
        this.resultadoExecucao = resultadoExecucao;
    }

    /**
     * Retorna a categoria pedagógica do erro detectado, caso a submissão tenha falhado.
     *
     * @return categoria do erro ou {@code null}
     */
    public CategoriaErro getCategoriaErroDetectada() {
        return categoriaErroDetectada;
    }

    /**
     * Define a categoria pedagógica do erro detectado.
     *
     * @param categoriaErroDetectada categoria do erro
     */
    public void setCategoriaErroDetectada(CategoriaErro categoriaErroDetectada) {
        this.categoriaErroDetectada = categoriaErroDetectada;
    }

    /**
     * Retorna a versão do motor de validação responsável pelo processamento.
     *
     * @return versão do validador
     */
    public String getVersaoValidador() {
        return versaoValidador;
    }

    /**
     * Define a versão do motor de validação responsável pelo processamento.
     *
     * @param versaoValidador versão do validador
     */
    public void setVersaoValidador(String versaoValidador) {
        this.versaoValidador = versaoValidador;
    }

    /**
     * Retorna o tempo gasto pelo validador em milissegundos.
     *
     * @return duração da validação em milissegundos
     */
    public long getTempoExecucaoEmMilissegundos() {
        return tempoExecucaoEmMilissegundos;
    }

    /**
     * Define o tempo gasto pelo validador em milissegundos.
     *
     * @param tempoExecucaoEmMilissegundos duração da validação em milissegundos
     */
    public void setTempoExecucaoEmMilissegundos(long tempoExecucaoEmMilissegundos) {
        this.tempoExecucaoEmMilissegundos = tempoExecucaoEmMilissegundos;
    }

    /**
     * Retorna a lista de ações do herói associadas a esta submissão.
     *
     * @return lista de ações do herói
     */
    public List<AcaoHeroi> getAcoes() {
        return acoes;
    }

    /**
     * Define a lista de ações do herói realizando cópia defensiva.
     *
     * @param acoes lista de ações do herói
     */
    public void setAcoes(List<AcaoHeroi> acoes) {
        this.acoes = acoes != null ? new ArrayList<>(acoes) : new ArrayList<>();
    }
}
