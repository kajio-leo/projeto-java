package org.example;

import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class MovimentoMapper implements RowMapper<Movimento> {

    @Override
    public Movimento mapRow(ResultSet rs, int rowNum) throws SQLException {
        Movimento movimento = new Movimento();
        movimento.setId(rs.getInt("id"));
        movimento.setEspecial(rs.getBoolean("especial"));
        movimento.setDisponivel(rs.getBoolean("disponivel"));
        movimento.setNome(rs.getString("nome"));
        movimento.setTipo(rs.getString("tipo"));
        movimento.setDano(rs.getInt("dano"));
        movimento.setAccuracy(rs.getInt("accuracy"));

        return movimento;
    }
}
