package com.javaquest.dominio;

/**
 * Representa um desafio pedagógico associado a um andar da torre no modelo de domínio.
 */
public class Desafio {
    private Long id;
    private Integer numeroAndar;
    private String objetivo;
    private String nivelDificuldade;

    /**
     * Construtor padrão sem argumentos.
     */
    public Desafio() {
    }

    /**
     * Cria um desafio com identificador, andar, objetivo e nível de dificuldade.
     *
     * @param id identificador único do desafio
     * @param numeroAndar número do andar na torre
     * @param objetivo objetivo pedagógico ou enunciado resumido do desafio
     * @param nivelDificuldade classificação de dificuldade do desafio
     */
    public Desafio(Long id, Integer numeroAndar, String objetivo, String nivelDificuldade) {
        this.id = id;
        this.numeroAndar = numeroAndar;
        this.objetivo = objetivo;
        this.nivelDificuldade = nivelDificuldade;
    }

    /**
     * Retorna o identificador do desafio.
     *
     * @return identificador único do desafio
     */
    public Long getId() {
        return id;
    }

    /**
     * Define o identificador do desafio.
     *
     * @param id identificador único do desafio
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Retorna o número do andar associado ao desafio.
     *
     * @return número do andar na torre
     */
    public Integer getNumeroAndar() {
        return numeroAndar;
    }

    /**
     * Define o número do andar associado ao desafio.
     *
     * @param numeroAndar número do andar na torre
     */
    public void setNumeroAndar(Integer numeroAndar) {
        this.numeroAndar = numeroAndar;
    }

    /**
     * Retorna o objetivo pedagógico do desafio.
     *
     * @return texto do objetivo
     */
    public String getObjetivo() {
        return objetivo;
    }

    /**
     * Define o objetivo pedagógico do desafio.
     *
     * @param objetivo texto do objetivo
     */
    public void setObjetivo(String objetivo) {
        this.objetivo = objetivo;
    }

    /**
     * Retorna o nível de dificuldade do desafio.
     *
     * @return classificação de dificuldade
     */
    public String getNivelDificuldade() {
        return nivelDificuldade;
    }

    /**
     * Define o nível de dificuldade do desafio.
     *
     * @param nivelDificuldade classificação de dificuldade
     */
    public void setNivelDificuldade(String nivelDificuldade) {
        this.nivelDificuldade = nivelDificuldade;
    }
}