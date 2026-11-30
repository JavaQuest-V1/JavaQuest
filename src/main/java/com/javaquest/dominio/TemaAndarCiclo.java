package com.javaquest.dominio;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Grade pedagógica oficial dos 10 andares do Ciclo 1 do Java Quest, cobrindo desde
 * variáveis e tipagem até o chefe integrador no andar 10.
 */
public enum TemaAndarCiclo {
    /** Andar 1 — Variáveis e Tipagem de dados. */
    ANDAR_01_VARIAVEIS_E_TIPAGEM(1, 1, "Variáveis e Tipagem de dados", false),
    /** Andar 2 — Dados primitivos. */
    ANDAR_02_DADOS_PRIMITIVOS(2, 1, "Dados primitivos", false),
    /** Andar 3 — Dados não primitivos. */
    ANDAR_03_DADOS_NAO_PRIMITIVOS(3, 1, "Dados Não primitivos", false),
    /** Andar 4 — Estruturas condicionais. */
    ANDAR_04_CONDICIONAIS(4, 1, "Condicionais", false),
    /** Andar 5 — Leitura de entrada com Scanner. */
    ANDAR_05_SCANNERS(5, 1, "Scanners", false),
    /** Andar 6 — Switch cases e tratamento de dados. */
    ANDAR_06_SWITCH_CASES_E_TRATAMENTO(6, 1, "Switch cases e tratamento de dados", false),
    /** Andar 7 — Uso de operador ternário para simplificar código. */
    ANDAR_07_USO_DE_TERNARIOS(7, 1, "Uso de Ternários para simplificar código", false),
    /** Andar 8 — Introdução a arrays. */
    ANDAR_08_INTRODUCAO_A_ARRAYS(8, 1, "Introdução a arrays", false),
    /** Andar 9 — Laços de repetição for e while. */
    ANDAR_09_LACO_FOR_E_WHILE(9, 1, "Laço For e while", false),
    /** Andar 10 — Chefe integrador reunindo todos os temas do ciclo. */
    ANDAR_10_BOSS_TODOS_OS_TEMAS(10, 1, "Boss desafio com todos os temas", true);

    private final int numeroAndarNaTorre;
    private final int numeroCicloDaJornada;
    private final String tituloTemaPedagogico;
    private final boolean andarEhDeChefe;

    TemaAndarCiclo(
            int numeroAndarNaTorre,
            int numeroCicloDaJornada,
            String tituloTemaPedagogico,
            boolean andarEhDeChefe) {
        this.numeroAndarNaTorre = numeroAndarNaTorre;
        this.numeroCicloDaJornada = numeroCicloDaJornada;
        this.tituloTemaPedagogico = tituloTemaPedagogico;
        this.andarEhDeChefe = andarEhDeChefe;
    }

    /**
     * Retorna o número do andar na torre.
     *
     * @return número do andar
     */
    public int getNumeroAndarNaTorre() {
        return numeroAndarNaTorre;
    }

    /**
     * Retorna o número do ciclo ao qual este tema pertence.
     *
     * @return número do ciclo
     */
    public int getNumeroCicloDaJornada() {
        return numeroCicloDaJornada;
    }

    /**
     * Retorna o título pedagógico exibível do andar.
     *
     * @return título do tema pedagógico
     */
    public String getTituloTemaPedagogico() {
        return tituloTemaPedagogico;
    }

    /**
     * Indica se este andar corresponde a um confronto de chefe.
     *
     * @return {@code true} se for andar de chefe
     */
    public boolean isAndarEhDeChefe() {
        return andarEhDeChefe;
    }

    /**
     * Busca o tema pedagógico correspondente ao número de andar informado.
     *
     * @param numeroAndarInformado número do andar na torre
     * @return {@link Optional} com o tema encontrado
     */
    public static Optional<TemaAndarCiclo> buscarTemaPorNumeroAndar(int numeroAndarInformado) {
        return Arrays.stream(values())
                .filter(temaAtual -> temaAtual.numeroAndarNaTorre == numeroAndarInformado)
                .findFirst();
    }

    /**
     * Lista todos os temas cadastrados pertencentes ao ciclo informado.
     *
     * @param numeroCicloInformado número do ciclo desejado
     * @return lista de temas pertencentes ao ciclo
     */
    public static List<TemaAndarCiclo> listarTemasDoCiclo(int numeroCicloInformado) {
        return Arrays.stream(values())
                .filter(temaAtual -> temaAtual.numeroCicloDaJornada == numeroCicloInformado)
                .toList();
    }
}
