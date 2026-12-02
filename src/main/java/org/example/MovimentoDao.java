package org.example;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MovimentoDao {

    private final JdbcTemplate template;

    public MovimentoDao(JdbcTemplate template) {
        this.template = template;
    }

    public List<Movimento> buscarGolpesPorNivel(int idPokemon, int nivel) {
        return template.query("""
                WITH aprendidos AS (
                    SELECT id_movimento, nivel, ordem,
                        ROW_NUMBER() OVER (PARTITION BY id_movimento ORDER BY nivel DESC, ordem DESC) AS ocorrencia
                    FROM pokemon_movimento_nivel
                    WHERE id_pokemon = ? AND nivel <= ?
                )
                SELECT m.*
                FROM aprendidos a
                JOIN movimento m ON m.id = a.id_movimento
                WHERE a.ocorrencia = 1
                ORDER BY a.nivel DESC, a.ordem DESC, m.id
                """, new MovimentoMapper(), idPokemon, nivel).stream()
                .filter(golpe -> golpe.efeito() != EfeitoMovimento.INDISPONIVEL)
                .sorted(Comparator.comparing(golpe -> !golpe.causaDano()))
                .limit(4)
                .toList();
    }

    public Movimento buscarStruggle() {
        return template.queryForObject("SELECT * FROM movimento WHERE id = 165", new MovimentoMapper());
    }

    public Map<String, Integer> buscarVantagens() {
        return template.query("SELECT tipo_ataque, tipo_defesa, porcentagem FROM vantagem_tipo", rs -> {
            Map<String, Integer> vantagens = new HashMap<>();
            while (rs.next()) {
                vantagens.put(rs.getString("tipo_ataque") + ":" + rs.getString("tipo_defesa"),
                        rs.getInt("porcentagem"));
            }
            return vantagens;
        });
    }
}
