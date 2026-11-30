package com.javaquest.service;

import com.javaquest.dominio.DefinicaoVarianteDesafioBlocos;
import java.util.List;
import java.util.Optional;

/**
 * Contrato para consulta de variantes de desafios em blocos por andar ou identificador.
 */
public interface ProvedorCatalogoDesafiosBlocos {

    /**
     * Lista todas as variantes ativas cadastradas para um determinado andar da torre.
     *
     * @param numeroAndarNaTorre número do andar desejado
     * @return lista de variantes ativas do andar
     */
    List<DefinicaoVarianteDesafioBlocos> listarVariantesAtivasPorAndar(int numeroAndarNaTorre);

    /**
     * Busca uma variante pelo seu identificador único no catálogo ou banco.
     *
     * @param identificadorDesafioNoBanco identificador numérico do desafio
     * @return {@link Optional} contendo a variante encontrada
     */
    Optional<DefinicaoVarianteDesafioBlocos> buscarVariantePorIdentificador(Long identificadorDesafioNoBanco);

    /**
     * Busca uma variante ativa pela combinação de número do andar e chave da variante.
     *
     * @param numeroAndarNaTorre número do andar na torre
     * @param chaveVarianteNoAndar chave textual da variante (ex.: {@code v1}, {@code v2})
     * @return {@link Optional} contendo a variante encontrada
     */
    Optional<DefinicaoVarianteDesafioBlocos> buscarVariantePorAndarEChave(int numeroAndarNaTorre, String chaveVarianteNoAndar);
}
