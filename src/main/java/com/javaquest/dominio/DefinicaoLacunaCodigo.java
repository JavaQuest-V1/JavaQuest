package com.javaquest.dominio;

import java.util.List;

/**
 * Representa uma lacuna obrigatória ({@code {{LACUNA_X}}}) no template de código
 * que deve ser preenchida pelo jogador com um dos blocos disponíveis.
 *
 * @param identificadorLacuna identificador único da lacuna dentro da variante (ex.: {@code LACUNA_1})
 * @param categoriaErroPadraoDaLacuna categoria de erro padrão quando preenchida incorretamente
 * @param respostasValidasComMarcadores lista de respostas aceitas contendo eventuais marcadores de parâmetro
 */
public record DefinicaoLacunaCodigo(
        String identificadorLacuna,
        CategoriaErro categoriaErroPadraoDaLacuna,
        List<String> respostasValidasComMarcadores) {
}
