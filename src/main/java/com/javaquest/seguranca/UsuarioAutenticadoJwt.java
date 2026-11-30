package com.javaquest.seguranca;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Representa o jogador autenticado de forma stateless a partir das claims do token JWT
 * emitido pelo Supabase Auth.
 *
 * @param identificadorUnicoJogador UUID único do jogador ({@code sub}) utilizado na autorização e RLS
 * @param emailContaGoogle endereço de e-mail vinculado à conta Google autenticada
 * @param nomeCompletoContaGoogle nome completo fornecido em {@code user_metadata}
 * @param urlFotoPerfilGoogle URL da foto de perfil retornada pelo provedor Google
 * @param provedorAutenticacao provedor validado a partir de {@code app_metadata.provider}
 * @param instanteExpiracaoToken instante de expiração ({@code exp}) do token JWT
 * @param identificadorSessaoAutenticada UUID da sessão ({@code session_id}) registrada no token
 */
public record UsuarioAutenticadoJwt(
        UUID identificadorUnicoJogador,
        String emailContaGoogle,
        String nomeCompletoContaGoogle,
        String urlFotoPerfilGoogle,
        String provedorAutenticacao,
        Instant instanteExpiracaoToken,
        UUID identificadorSessaoAutenticada) {

    /**
     * Extrai os dados de identidade do jogador a partir de um token {@link Jwt} já validado.
     *
     * @param tokenJwtValidado token JWT validado pelo {@code JwtDecoder}
     * @return instância imutável de {@link UsuarioAutenticadoJwt}
     * @throws IllegalArgumentException caso a claim {@code sub} ou {@code session_id} seja ausente ou inválida
     */
    public static UsuarioAutenticadoJwt extrairDeTokenJwt(Jwt tokenJwtValidado) {
        String assuntoToken = tokenJwtValidado.getSubject();
        if (assuntoToken == null || assuntoToken.isBlank()) {
            throw new IllegalArgumentException("Token JWT sem identificador sub do jogador.");
        }
        UUID identificadorJogador = UUID.fromString(assuntoToken);
        String emailGoogle = tokenJwtValidado.getClaimAsString("email");

        String nomeGoogle = null;
        String fotoGoogle = null;
        Object metadadosUsuarioBrutos = tokenJwtValidado.getClaims().get("user_metadata");
        if (metadadosUsuarioBrutos instanceof Map<?, ?> mapaMetadadosUsuario) {
            nomeGoogle = primeiroTextoValido(mapaMetadadosUsuario.get("full_name"), mapaMetadadosUsuario.get("name"));
            fotoGoogle = primeiroTextoValido(mapaMetadadosUsuario.get("avatar_url"), mapaMetadadosUsuario.get("picture"));
        }

        // provedor vem de app_metadata (controlado pelo servidor do Supabase, nunca editavel pelo cliente)
        String provedorApp = null;
        Object metadadosAppBrutos = tokenJwtValidado.getClaims().get("app_metadata");
        if (metadadosAppBrutos instanceof Map<?, ?> mapaMetadadosApp) {
            provedorApp = primeiroTextoValido(mapaMetadadosApp.get("provider"), null);
        }

        return new UsuarioAutenticadoJwt(
                identificadorJogador,
                emailGoogle,
                nomeGoogle,
                fotoGoogle,
                provedorApp,
                tokenJwtValidado.getExpiresAt(),
                UUID.fromString(tokenJwtValidado.getClaimAsString("session_id")));
    }

    /**
     * Sugere o primeiro nome da conta Google para pré-preenchimento do apelido no onboarding (RF-02).
     *
     * @return primeiro nome do usuário ou string vazia quando indisponível
     */
    public String sugerirPrimeiroNomeApelido() {
        if (nomeCompletoContaGoogle == null || nomeCompletoContaGoogle.isBlank()) {
            return "";
        }
        return nomeCompletoContaGoogle.trim().split("\\s+")[0];
    }

    private static String primeiroTextoValido(Object primeiraOpcao, Object segundaOpcao) {
        if (primeiraOpcao instanceof String texto && !texto.isBlank()) {
            return texto.trim();
        }
        if (segundaOpcao instanceof String texto && !texto.isBlank()) {
            return texto.trim();
        }
        return null;
    }
}
