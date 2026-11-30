package com.javaquest.dominio;

/**
 * Entidade de domínio que representa o jogador da plataforma Java Quest, reunindo dados da conta Google,
 * apelido, perfil de onboarding, avatar, armamento equipado e progresso na torre.
 */
public class Jogador {
    private String email;
    private String nome;
    private String fotoPerfil;
    private String apelido;
    private NivelExperiencia nivelExperiencia;
    private CanalAquisicao canalAquisicao;
    private Avatar avatar;
    private Armamento armamentoAtual;
    private ProgressoJogador progresso;

    /**
     * Construtor padrão sem argumentos.
     */
    public Jogador() {
    }

    /**
     * Sugere o primeiro nome da conta Google como apelido inicial no onboarding (RF-02).
     *
     * @return primeiro nome do jogador ou string vazia quando o nome não está preenchido
     */
    public String sugerirApelido() {
        if (this.nome == null || this.nome.isBlank()) {
            return "";
        }
        return this.nome.trim().split("\\s+")[0];
    }

    /**
     * Define o apelido escolhido pelo jogador.
     *
     * @param apelido apelido exibido para o herói
     */
    public void definirApelido(String apelido) {
        this.apelido = apelido;
    }

    /**
     * Define o nível de experiência em Java declarado pelo jogador.
     *
     * @param nivel nível de experiência selecionado
     */
    public void definirNivelExperiencia(NivelExperiencia nivel) {
        this.nivelExperiencia = nivel;
    }

    /**
     * Define o canal de aquisição informado pelo jogador.
     *
     * @param canal canal de aquisição selecionado
     */
    public void definirCanalAquisicao(CanalAquisicao canal) {
        this.canalAquisicao = canal;
    }

    /**
     * Equipa inicialmente o armamento selecionado pelo jogador.
     *
     * @param arma armamento escolhido
     */
    public void escolherArmamento(Armamento arma) {
        this.armamentoAtual = arma;
    }

    /**
     * Troca o armamento equipado apenas quando o estado atual de progresso permite troca (RF-08).
     *
     * @param arma novo armamento desejado
     */
    public void trocarArmamento(Armamento arma) {
        if (this.progresso != null && this.progresso.podeTrocarArmamento()) {
            this.armamentoAtual = arma;
        }
    }

    /**
     * Retorna o endereço de e-mail do jogador.
     *
     * @return e-mail vinculado à conta
     */
    public String getEmail() {
        return email;
    }

    /**
     * Define o endereço de e-mail do jogador.
     *
     * @param email e-mail vinculado à conta
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Retorna o nome completo da conta Google do jogador.
     *
     * @return nome completo
     */
    public String getNome() {
        return nome;
    }

    /**
     * Define o nome completo da conta Google do jogador.
     *
     * @param nome nome completo
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Retorna a URL da foto de perfil do jogador.
     *
     * @return URL da foto de perfil
     */
    public String getFotoPerfil() {
        return fotoPerfil;
    }

    /**
     * Define a URL da foto de perfil do jogador.
     *
     * @param fotoPerfil URL da foto de perfil
     */
    public void setFotoPerfil(String fotoPerfil) {
        this.fotoPerfil = fotoPerfil;
    }

    /**
     * Retorna o apelido do herói.
     *
     * @return apelido do herói
     */
    public String getApelido() {
        return apelido;
    }

    /**
     * Define o apelido do herói.
     *
     * @param apelido apelido do herói
     */
    public void setApelido(String apelido) {
        this.apelido = apelido;
    }

    /**
     * Retorna o nível de experiência do jogador.
     *
     * @return nível de experiência
     */
    public NivelExperiencia getNivelExperiencia() {
        return nivelExperiencia;
    }

    /**
     * Define o nível de experiência do jogador.
     *
     * @param nivelExperiencia nível de experiência
     */
    public void setNivelExperiencia(NivelExperiencia nivelExperiencia) {
        this.nivelExperiencia = nivelExperiencia;
    }

    /**
     * Retorna o canal de aquisição informado pelo jogador.
     *
     * @return canal de aquisição
     */
    public CanalAquisicao getCanalAquisicao() {
        return canalAquisicao;
    }

    /**
     * Define o canal de aquisição informado pelo jogador.
     *
     * @param canalAquisicao canal de aquisição
     */
    public void setCanalAquisicao(CanalAquisicao canalAquisicao) {
        this.canalAquisicao = canalAquisicao;
    }

    /**
     * Retorna o avatar associado ao jogador.
     *
     * @return instância de {@link Avatar}
     */
    public Avatar getAvatar() {
        return avatar;
    }

    /**
     * Define o avatar associado ao jogador.
     *
     * @param avatar instância de {@link Avatar}
     */
    public void setAvatar(Avatar avatar) {
        this.avatar = avatar;
    }

    /**
     * Retorna o armamento atualmente equipado pelo herói.
     *
     * @return armamento atual
     */
    public Armamento getArmamentoAtual() {
        return armamentoAtual;
    }

    /**
     * Define o armamento atualmente equipado pelo herói.
     *
     * @param armamentoAtual armamento a equipar
     */
    public void setArmamentoAtual(Armamento armamentoAtual) {
        this.armamentoAtual = armamentoAtual;
    }

    /**
     * Retorna o estado de progresso do jogador na torre.
     *
     * @return instância de {@link ProgressoJogador}
     */
    public ProgressoJogador getProgresso() {
        return progresso;
    }

    /**
     * Define o estado de progresso do jogador na torre.
     *
     * @param progresso instância de {@link ProgressoJogador}
     */
    public void setProgresso(ProgressoJogador progresso) {
        this.progresso = progresso;
    }
}