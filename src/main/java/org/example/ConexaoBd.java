package org.example;

import org.apache.commons.dbcp2.BasicDataSource;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.SQLException;

public class ConexaoBd implements AutoCloseable {

    private final JdbcTemplate template;
    private final BasicDataSource basicDataSource;

    public ConexaoBd() {
        BasicDataSource basicDataSource = new BasicDataSource();
        basicDataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        basicDataSource.setUrl(System.getenv().getOrDefault("POKEMON_DB_URL",
                "jdbc:mysql://localhost:3306/pokemon"));
        basicDataSource.setUsername(System.getenv().getOrDefault("POKEMON_DB_USUARIO", "leo"));
        basicDataSource.setPassword(System.getenv().getOrDefault("POKEMON_DB_SENHA", "L$olindo69"));
        basicDataSource.addConnectionProperty("connectTimeout", "3000");
        basicDataSource.addConnectionProperty("socketTimeout", "5000");

        this.basicDataSource = basicDataSource;
        this.template = new JdbcTemplate(basicDataSource);
    }

    @Override
    public void close() throws SQLException {
        basicDataSource.close();
    }

    public JdbcTemplate getTemplate() {
        return template;
    }

    public BasicDataSource getBasicDataSource() {
        return basicDataSource;
    }
}
