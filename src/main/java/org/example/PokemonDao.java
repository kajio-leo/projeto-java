package org.example;

import org.example.Exceptions.PokemonNaoEncontradoException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Locale;

public class PokemonDao {

    private final JdbcTemplate jdbcTemplate;

    public PokemonDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Pokemon buscarAtributos(String nome) throws PokemonNaoEncontradoException {
        String busca = switch (nome.strip().toLowerCase(Locale.ROOT)) {
            case "nidoran-f", "nidoran f" -> "Nidoran♀";
            case "nidoran-m", "nidoran m" -> "Nidoran♂";
            case "mr mime", "mrmime" -> "Mr. Mime";
            case "farfetchd", "farfetch'd" -> "Farfetch’d";
            default -> nome.strip();
        };
        try {
            return jdbcTemplate.queryForObject("SELECT * FROM pokemon WHERE nome = ?", new PokemonMapper(), busca);
        } catch (EmptyResultDataAccessException e) {
            throw new PokemonNaoEncontradoException(nome);
        }
    }

    public List<Pokemon> sortearEquipe() {
        return jdbcTemplate.query("SELECT * FROM pokemon ORDER BY RAND() LIMIT ?",
                new PokemonMapper(), Batalha.TAMANHO_EQUIPE);
    }
}
