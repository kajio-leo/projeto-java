package org.example;

import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class PlayerMapper implements RowMapper<Player> {
    @Override
    public Player mapRow(ResultSet rs, int rowNum) throws SQLException {
        Player player = new Player();
        player.setId(rs.getLong("id"));
        player.setNome(rs.getString("nome"));
        player.setPartidas(rs.getInt("qtd_partidas"));
        player.setVitorias(rs.getInt("qtd_vitorias"));
        return player;
    }
}
