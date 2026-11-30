package com.javaquest.dominio;

import java.util.Date;

/**
 * Entidade de domínio que representa uma sessão autenticada baseada em token JWT e sua validade.
 */
public class SessaoAutenticada {
    private String tokenJwt;
    private Date expiracao;
    private boolean estaValida;

    /**
     * Construtor padrão sem argumentos.
     */
    public SessaoAutenticada() {
    }

    /**
     * Cria uma sessão autenticada informando o token JWT, data de expiração e validade inicial.
     *
     * @param tokenJwt token JWT associado à sessão
     * @param expiracao data de expiração do token
     * @param estaValida indica se a sessão está inicialmente válida
     */
    public SessaoAutenticada(String tokenJwt, Date expiracao, boolean estaValida) {
        this.tokenJwt = tokenJwt;
        this.expiracao = expiracao;
        this.estaValida = estaValida;
    }

    /**
     * Marca esta sessão como inválida, encerrando seu uso.
     */
    public void invalidar() {
        this.estaValida = false;
    }

    /**
     * Retorna o token JWT armazenado na sessão.
     *
     * @return token JWT
     */
    public String getTokenJwt() {
        return tokenJwt;
    }

    /**
     * Define o token JWT da sessão.
     *
     * @param tokenJwt token JWT
     */
    public void setTokenJwt(String tokenJwt) {
        this.tokenJwt = tokenJwt;
    }

    /**
     * Retorna a data de expiração do token JWT.
     *
     * @return data de expiração
     */
    public Date getExpiracao() {
        return expiracao;
    }

    /**
     * Define a data de expiração do token JWT.
     *
     * @param expiracao data de expiração
     */
    public void setExpiracao(Date expiracao) {
        this.expiracao = expiracao;
    }

    /**
     * Indica se a sessão ainda se encontra válida.
     *
     * @return {@code true} se a sessão estiver válida
     */
    public boolean isEstaValida() {
        return estaValida;
    }

    /**
     * Define o estado de validade da sessão.
     *
     * @param estaValida estado de validade
     */
    public void setEstaValida(boolean estaValida) {
        this.estaValida = estaValida;
    }
}