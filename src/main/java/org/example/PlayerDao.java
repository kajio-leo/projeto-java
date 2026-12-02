package org.example;

import org.example.Exceptions.CadastroInvalidoException;
import org.example.Exceptions.EquipeInvalidaException;
import org.example.Exceptions.UsuarioInvalidoException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public class PlayerDao {

    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate transacao;

    public PlayerDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        transacao = new TransactionTemplate(new DataSourceTransactionManager(
                Objects.requireNonNull(jdbcTemplate.getDataSource())));
    }

    public Player buscarPlayer(long id) {
        Player player = jdbcTemplate.queryForObject("""
                SELECT p.id, p.nome, COUNT(b.id) AS qtd_partidas, COALESCE(SUM(b.venceu), 0) AS qtd_vitorias
                FROM player p
                LEFT JOIN batalha b ON b.id_player = p.id
                WHERE p.id = ?
                GROUP BY p.id, p.nome
                """, new PlayerMapper(), id);
        player.setTime(buscarEquipe(id));
        return player;
    }

    public Player autenticarPlayer(String email, char[] senha) throws UsuarioInvalidoException {
        try {
            Long id = jdbcTemplate.queryForObject("SELECT id FROM player WHERE email = ?", Long.class,
                    normalizarEmail(email));
            String hash = jdbcTemplate.queryForObject("SELECT senha_hash FROM player WHERE id = ?", String.class, id);
            if (!Senha.confere(senha, hash)) {
                throw new UsuarioInvalidoException();
            }
            return buscarPlayer(id);
        } catch (EmptyResultDataAccessException e) {
            throw new UsuarioInvalidoException();
        }
    }

    public void cadastrar(String nome, String email, char[] senha) throws CadastroInvalidoException {
        String nomeLimpo = nome.strip();
        String emailLimpo = normalizarEmail(email);
        if (nomeLimpo.isEmpty() || nomeLimpo.length() > 80) {
            throw new CadastroInvalidoException("Informe um nome de até 80 caracteres.");
        }
        if (emailLimpo.length() > 254 || !emailLimpo.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new CadastroInvalidoException("Informe um e-mail válido.");
        }
        if (senha.length < 8) {
            throw new CadastroInvalidoException("A senha precisa ter pelo menos 8 caracteres.");
        }
        try {
            jdbcTemplate.update("INSERT INTO player (nome, email, senha_hash) VALUES (?, ?, ?)",
                    nomeLimpo, emailLimpo, Senha.criar(senha));
        } catch (DuplicateKeyException e) {
            throw new CadastroInvalidoException("Este e-mail já está cadastrado.");
        }
    }

    public List<Pokemon> buscarEquipe(long idPlayer) {
        return jdbcTemplate.query("""
                SELECT p.*
                FROM player_pokemon pp
                JOIN pokemon p ON p.id = pp.id_pokemon
                WHERE pp.id_player = ?
                ORDER BY pp.posicao
                """, new PokemonMapper(), idPlayer);
    }

    public void adicionarPokemon(long idPlayer, Pokemon pokemon) throws EquipeInvalidaException {
        String erro = transacao.execute(status -> {
            jdbcTemplate.queryForObject("SELECT id FROM player WHERE id = ? FOR UPDATE", Long.class, idPlayer);
            if (buscarEquipe(idPlayer).stream().anyMatch(p -> p.getId() == pokemon.getId())) {
                return pokemon.getNome() + " já está no time.";
            }
            List<Integer> posicoes = jdbcTemplate.queryForList(
                    "SELECT posicao FROM player_pokemon WHERE id_player = ?", Integer.class, idPlayer);
            for (int posicao = 1; posicao <= Batalha.TAMANHO_EQUIPE; posicao++) {
                if (!posicoes.contains(posicao)) {
                    jdbcTemplate.update(
                            "INSERT INTO player_pokemon (id_player, posicao, id_pokemon) VALUES (?, ?, ?)",
                            idPlayer, posicao, pokemon.getId());
                    return null;
                }
            }
            return "Seu time já tem seis Pokémon.";
        });
        if (erro != null) {
            throw new EquipeInvalidaException(erro);
        }
    }

    public void removerPokemon(long idPlayer, int idPokemon) {
        jdbcTemplate.update("DELETE FROM player_pokemon WHERE id_player = ? AND id_pokemon = ?", idPlayer, idPokemon);
    }

    public void registrarBatalha(long idPlayer, UUID idBatalha, boolean venceu) {
        jdbcTemplate.update("""
                INSERT INTO batalha (id, id_player, venceu) VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE id = batalha.id
                """, idBatalha.toString(), idPlayer, venceu);
    }

    private String normalizarEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
