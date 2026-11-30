package com.javaquest.repository;

import com.javaquest.dominio.DefinicaoVarianteDesafioBlocos;
import tools.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Repositório JDBC para leitura dos catálogos 2D (aparência do herói, armamentos e inimigos),
 * ciclos, andares e definições de desafios em blocos armazenados no schema {@code javaquest} do Supabase.
 */
@Repository
public class RepositorioCatalogoBancoSupabase {

    private final NamedParameterJdbcTemplate templateJdbcNomeado;

    private final ObjectMapper conversorJson;

    /**
     * Inicializa o repositório de catálogo com o template JDBC e o conversor JSON.
     *
     * @param templateJdbcNomeado template JDBC com suporte a parâmetros nomeados
     * @param conversorJson conversor JSON para leitura das definições de blocos
     */
    public RepositorioCatalogoBancoSupabase(NamedParameterJdbcTemplate templateJdbcNomeado, ObjectMapper conversorJson) {
        this.conversorJson = Objects.requireNonNull(conversorJson);
        this.templateJdbcNomeado = Objects.requireNonNull(templateJdbcNomeado);
    }

    /**
     * Busca a aparência padrão 2D ({@code HERO_DEFAULT_2D}) cadastrada no catálogo.
     *
     * @return {@link Optional} contendo a aparência padrão, se cadastrada
     */
    public Optional<RegistroAparenciaHeroi2D> buscarAparenciaPadraoHeroi() {
        String consultaSql = """
                SELECT id, name, sprite_sheet_url, frame_width, frame_height, animations::text AS animations_json
                FROM javaquest.hero_skins
                WHERE id = 'HERO_DEFAULT_2D'
                """;
        List<RegistroAparenciaHeroi2D> resultado = templateJdbcNomeado.query(
                consultaSql,
                (rs, numeroLinha) -> new RegistroAparenciaHeroi2D(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("sprite_sheet_url"),
                        rs.getInt("frame_width"),
                        rs.getInt("frame_height"),
                        rs.getString("animations_json")));
        return resultado.stream().findFirst();
    }

    /**
     * Lista todos os armamentos ativos do catálogo ordenados por identificador.
     *
     * @return lista de armamentos 2D ativos
     */
    public List<RegistroArmamentoCatalogo2D> listarArmamentosAtivos() {
        String consultaSql = """
                SELECT id, name, damage_type, attack_range, sprite_sheet_url, animation_metadata::text AS animation_json, is_active
                FROM javaquest.weapons
                WHERE is_active = true
                ORDER BY id
                """;
        return templateJdbcNomeado.query(
                consultaSql,
                (rs, numeroLinha) -> new RegistroArmamentoCatalogo2D(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("damage_type"),
                        rs.getString("attack_range"),
                        rs.getString("sprite_sheet_url"),
                        rs.getString("animation_json"),
                        rs.getBoolean("is_active")));
    }

    /**
     * Lista todos os ciclos cadastrados no banco ordenados pelo número do ciclo.
     *
     * @return lista ordenada de ciclos do catálogo
     */
    public List<RegistroCicloCatalogo> listarTodosCiclos() {
        String consultaSql = """
                SELECT cycle_number, title, published_at, start_floor, end_floor
                FROM javaquest.cycles
                ORDER BY cycle_number
                """;
        return templateJdbcNomeado.query(
                consultaSql,
                (rs, numeroLinha) -> new RegistroCicloCatalogo(
                        rs.getInt("cycle_number"),
                        rs.getString("title"),
                        rs.getObject("published_at", OffsetDateTime.class),
                        rs.getInt("start_floor"),
                        rs.getInt("end_floor")));
    }

    /**
     * Lista os andares pertencentes a um ciclo específico em ordem crescente.
     *
     * @param numeroCicloInformado número do ciclo desejado
     * @return lista ordenada de andares do ciclo
     */
    public List<RegistroAndarCatalogo> listarAndaresPorCiclo(int numeroCicloInformado) {
        String consultaSql = """
                SELECT floor_number, cycle_number, topic, learning_objective, difficulty, is_boss
                FROM javaquest.floors
                WHERE cycle_number = :numeroCiclo
                ORDER BY floor_number
                """;
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("numeroCiclo", numeroCicloInformado);

        return templateJdbcNomeado.query(
                consultaSql,
                parametros,
                (rs, numeroLinha) -> new RegistroAndarCatalogo(
                        rs.getInt("floor_number"),
                        rs.getInt("cycle_number"),
                        rs.getString("topic"),
                        rs.getString("learning_objective"),
                        rs.getString("difficulty"),
                        rs.getBoolean("is_boss")));
    }

    /**
     * Lista os inimigos configurados para um determinado andar da torre.
     *
     * @param numeroAndarInformado número do andar na torre
     * @return lista de inimigos e suas respectivas quantidades no andar
     */
    public List<RegistroInimigoAndar> listarInimigosPorAndar(int numeroAndarInformado) {
        String consultaSql = """
                SELECT e.id, e.name, e.is_boss, e.sprite_sheet_url, e.animation_metadata::text AS animation_json, fe.quantity
                FROM javaquest.floor_enemies fe
                JOIN javaquest.enemies e ON e.id = fe.enemy_id
                WHERE fe.floor_number = :numeroAndar
                ORDER BY e.id
                """;
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("numeroAndar", numeroAndarInformado);

        return templateJdbcNomeado.query(
                consultaSql,
                parametros,
                (rs, numeroLinha) -> new RegistroInimigoAndar(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getBoolean("is_boss"),
                        rs.getString("sprite_sheet_url"),
                        rs.getString("animation_json"),
                        rs.getInt("quantity")));
    }

    /**
     * Busca os metadados públicos de um desafio sem expor regras internas de validação (RNF-11).
     *
     * @param identificadorDesafio identificador numérico do desafio na tabela {@code javaquest.challenges}
     * @return {@link Optional} com os metadados do desafio encontrado
     */
    public Optional<RegistroMetadadosDesafioBanco> buscarMetadadosDesafioPorId(long identificadorDesafio) {
        String consultaSql = """
                SELECT id, floor_number, variant_key, revision, description, scenario::text AS scenario_json, active
                FROM javaquest.challenges
                WHERE id = :identificadorDesafio
                """;
        MapSqlParameterSource parametros = new MapSqlParameterSource()
                .addValue("identificadorDesafio", identificadorDesafio);

        List<RegistroMetadadosDesafioBanco> resultados = templateJdbcNomeado.query(
                consultaSql,
                parametros,
                (rs, numeroLinha) -> new RegistroMetadadosDesafioBanco(
                        rs.getLong("id"),
                        rs.getInt("floor_number"),
                        rs.getString("variant_key"),
                        rs.getInt("revision"),
                        rs.getString("description"),
                        rs.getString("scenario_json"),
                        rs.getBoolean("active")));
        return resultados.stream().findFirst();
    }

    /**
     * Carrega e desserializa a definição completa de blocos de um desafio para uso interno no servidor.
     *
     * @param identificadorDesafio identificador do desafio no banco
     * @param numeroAndar número do andar correspondente ao desafio
     * @return definição completa da variante do desafio em blocos
     * @throws IllegalStateException caso a definição de blocos não exista para o desafio e andar informados
     */
    public DefinicaoVarianteDesafioBlocos buscarDefinicaoDaTentativa(long identificadorDesafio, int numeroAndar) {
        String consulta = """
                SELECT (definicao_blocos || jsonb_build_object(
                    'identificadorDesafioNoBanco', id, 'numeroAndarNaTorre', floor_number,
                    'chaveVarianteNoAndar', variant_key, 'numeroRevisaoVariante', revision,
                    'varianteAtivaNoCatalogo', active))::text
                FROM javaquest.challenges
                WHERE id=:desafio AND floor_number=:andar AND definicao_blocos IS NOT NULL
                """;
        var parametros = new MapSqlParameterSource("desafio", identificadorDesafio).addValue("andar", numeroAndar);
        return templateJdbcNomeado.query(consulta, parametros, (registro, indice) ->
                conversorJson.readValue(registro.getString(1), DefinicaoVarianteDesafioBlocos.class))
                .stream().findFirst().orElseThrow(() -> new IllegalStateException(
                        "Definicao de blocos ausente para o desafio " + identificadorDesafio + " no andar " + numeroAndar));
    }

    /**
     * Registro de metadados públicos de um desafio armazenado no banco.
     *
     * @param identificadorDesafioNoBanco identificador único do desafio
     * @param numeroAndarNaTorre número do andar ao qual o desafio pertence
     * @param chaveVarianteNoAndar chave da variante dentro do andar
     * @param numeroRevisaoVariante número da revisão do desafio
     * @param enunciadoNoBanco enunciado descritivo armazenado no banco
     * @param cenarioArenaJson configuração JSON do cenário da arena
     * @param desafioAtivo indica se a variante está ativa no catálogo
     */
    public record RegistroMetadadosDesafioBanco(
            long identificadorDesafioNoBanco,
            int numeroAndarNaTorre,
            String chaveVarianteNoAndar,
            int numeroRevisaoVariante,
            String enunciadoNoBanco,
            String cenarioArenaJson,
            boolean desafioAtivo) {
    }

    /**
     * Registro de aparência visual 2D do herói.
     *
     * @param codigoAparencia código identificador da aparência (ex.: {@code HERO_DEFAULT_2D})
     * @param nomeAparencia nome exibível da aparência
     * @param urlSpritesheet2D caminho ou URL do spritesheet 2D
     * @param larguraFramePixels largura de cada quadro em pixels
     * @param alturaFramePixels altura de cada quadro em pixels
     * @param metadadosAnimacoesJson metadados das animações em JSON
     */
    public record RegistroAparenciaHeroi2D(
            String codigoAparencia,
            String nomeAparencia,
            String urlSpritesheet2D,
            int larguraFramePixels,
            int alturaFramePixels,
            String metadadosAnimacoesJson) {
    }

    /**
     * Registro de armamento 2D presente no catálogo do jogo.
     *
     * @param codigoArmamento código único do armamento (ex.: {@code SWORD} ou {@code STAFF})
     * @param nomeArmamento nome exibível do armamento
     * @param tipoDanoBanco tipo de dano configurado no banco
     * @param alcanceAtaqueBanco alcance de ataque configurado no banco
     * @param urlSpritesheet2D caminho ou URL do spritesheet 2D
     * @param metadadosAnimacaoJson metadados da animação do armamento em JSON
     * @param armamentoAtivo indica se o armamento está ativo para seleção
     */
    public record RegistroArmamentoCatalogo2D(
            String codigoArmamento,
            String nomeArmamento,
            String tipoDanoBanco,
            String alcanceAtaqueBanco,
            String urlSpritesheet2D,
            String metadadosAnimacaoJson,
            boolean armamentoAtivo) {
    }

    /**
     * Registro de um ciclo da torre no catálogo.
     *
     * @param numeroCiclo número sequencial do ciclo
     * @param tituloCiclo título temático do ciclo
     * @param dataPublicacao data/hora de publicação no catálogo (nulo se ainda não publicado)
     * @param andarInicial primeiro andar do ciclo
     * @param andarFinal último andar (chefe) do ciclo
     */
    public record RegistroCicloCatalogo(
            int numeroCiclo,
            String tituloCiclo,
            OffsetDateTime dataPublicacao,
            int andarInicial,
            int andarFinal) {

        /**
         * Indica se o ciclo já foi publicado e está disponível no catálogo.
         *
         * @return {@code true} quando {@code dataPublicacao} não é nulo
         */
        public boolean cicloEstaPublicado() {
            return dataPublicacao != null;
        }
    }

    /**
     * Registro de um andar da torre no catálogo pedagógico.
     *
     * @param numeroAndar número global do andar na torre
     * @param numeroCiclo número do ciclo ao qual o andar pertence
     * @param temaAndar tópico principal de Java trabalhado no andar
     * @param objetivoPedagogico objetivo de aprendizagem do andar
     * @param nivelDificuldade classificação de dificuldade do andar
     * @param andarDeChefe indica se o andar representa um confronto de chefe
     */
    public record RegistroAndarCatalogo(
            int numeroAndar,
            int numeroCiclo,
            String temaAndar,
            String objetivoPedagogico,
            String nivelDificuldade,
            boolean andarDeChefe) {
    }

    /**
     * Registro de inimigo configurado em um andar específico.
     *
     * @param identificadorInimigo identificador único do inimigo no catálogo
     * @param nomeInimigo nome exibível do inimigo
     * @param inimigoEhChefe indica se o inimigo é um chefe de ciclo
     * @param urlSpritesheet2D caminho ou URL do spritesheet 2D do inimigo
     * @param metadadosAnimacaoJson metadados das animações do inimigo em JSON
     * @param quantidadeNoAndar quantidade de unidades desse inimigo presentes no andar
     */
    public record RegistroInimigoAndar(
            long identificadorInimigo,
            String nomeInimigo,
            boolean inimigoEhChefe,
            String urlSpritesheet2D,
            String metadadosAnimacaoJson,
            int quantidadeNoAndar) {
    }
}
