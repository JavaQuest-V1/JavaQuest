package com.javaquest.dominio;

/**
 * Representa uma dica pedagógica associada a uma categoria de erro para auxiliar o jogador após uma falha.
 */
public class Dica {
    private String texto;
    private CategoriaErro categoriaErro;

    /**
     * Construtor padrão sem argumentos.
     */
    public Dica() {
    }

    /**
     * Cria uma dica pedagógica com texto orientativo e categoria de erro correspondente.
     *
     * @param texto texto explicativo exibido ao jogador
     * @param categoriaErro categoria de erro para a qual a dica é aplicável
     */
    public Dica(String texto, CategoriaErro categoriaErro) {
        this.texto = texto;
        this.categoriaErro = categoriaErro;
    }

    /**
     * Retorna o texto explicativo da dica.
     *
     * @return texto da dica pedagógica
     */
    public String getTexto() {
        return texto;
    }

    /**
     * Define o texto explicativo da dica.
     *
     * @param texto texto da dica pedagógica
     */
    public void setTexto(String texto) {
        this.texto = texto;
    }

    /**
     * Retorna a categoria de erro vinculada a esta dica.
     *
     * @return categoria de erro correspondente
     */
    public CategoriaErro getCategoriaErro() {
        return categoriaErro;
    }

    /**
     * Define a categoria de erro vinculada a esta dica.
     *
     * @param categoriaErro categoria de erro correspondente
     */
    public void setCategoriaErro(CategoriaErro categoriaErro) {
        this.categoriaErro = categoriaErro;
    }
}