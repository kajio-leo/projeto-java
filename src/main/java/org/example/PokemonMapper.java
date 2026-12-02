package org.example;

import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class PokemonMapper implements RowMapper<Pokemon> {

    @Override
    public Pokemon mapRow(ResultSet rs, int rowNum) throws SQLException {
        Pokemon pokemon = new Pokemon();
        pokemon.setId(rs.getInt("id"));
        pokemon.setTipos(rs.getString("tipo1"), rs.getString("tipo2"));
        pokemon.setNivel(rs.getInt("nivel"));
        pokemon.setAtributos(rs.getInt("ataque"), rs.getInt("defesa"), rs.getInt("ataque_especial"),
                rs.getInt("defesa_especial"), rs.getInt("velocidade"));
        pokemon.setNome(rs.getString("nome"));
        pokemon.setVida(rs.getInt("vida"));

        pokemon.setVidaAtual(pokemon.getVida());
        pokemon.setAcordado(true);
        return pokemon;
    }
}
