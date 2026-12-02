CREATE DATABASE IF NOT EXISTS pokemon
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE pokemon;

CREATE TABLE IF NOT EXISTS pokemon (
    id SMALLINT UNSIGNED PRIMARY KEY,
    nome VARCHAR(40) NOT NULL UNIQUE,
    tipo1 VARCHAR(12) NOT NULL,
    tipo2 VARCHAR(12),
    nivel TINYINT UNSIGNED NOT NULL DEFAULT 60 CHECK (nivel = 60),
    vida SMALLINT UNSIGNED NOT NULL CHECK (vida > 0),
    ataque SMALLINT UNSIGNED NOT NULL CHECK (ataque > 0),
    defesa SMALLINT UNSIGNED NOT NULL CHECK (defesa > 0),
    ataque_especial SMALLINT UNSIGNED NOT NULL CHECK (ataque_especial > 0),
    defesa_especial SMALLINT UNSIGNED NOT NULL CHECK (defesa_especial > 0),
    velocidade SMALLINT UNSIGNED NOT NULL CHECK (velocidade > 0)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS movimento (
    id SMALLINT UNSIGNED PRIMARY KEY,
    nome VARCHAR(40) NOT NULL UNIQUE,
    tipo VARCHAR(12) NOT NULL,
    dano TINYINT UNSIGNED NOT NULL,
    accuracy TINYINT UNSIGNED NOT NULL CHECK (accuracy <= 100),
    especial BOOLEAN NOT NULL,
    disponivel BOOLEAN NOT NULL
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS pokemon_movimento (
    id_pokemon SMALLINT UNSIGNED NOT NULL,
    id_movimento SMALLINT UNSIGNED NOT NULL,
    PRIMARY KEY (id_pokemon, id_movimento),
    FOREIGN KEY (id_pokemon) REFERENCES pokemon(id),
    FOREIGN KEY (id_movimento) REFERENCES movimento(id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS vantagem_tipo (
    tipo_ataque VARCHAR(12) NOT NULL,
    tipo_defesa VARCHAR(12) NOT NULL,
    porcentagem TINYINT UNSIGNED NOT NULL CHECK (porcentagem IN (0, 50, 200)),
    PRIMARY KEY (tipo_ataque, tipo_defesa)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS player (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(80) NOT NULL,
    email VARCHAR(254) COLLATE utf8mb4_0900_as_ci NOT NULL UNIQUE,
    senha_hash VARCHAR(128) NOT NULL
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS player_pokemon (
    id_player INT UNSIGNED NOT NULL,
    posicao TINYINT UNSIGNED NOT NULL CHECK (posicao BETWEEN 1 AND 6),
    id_pokemon SMALLINT UNSIGNED NOT NULL,
    PRIMARY KEY (id_player, posicao),
    UNIQUE (id_player, id_pokemon),
    FOREIGN KEY (id_player) REFERENCES player(id) ON DELETE CASCADE,
    FOREIGN KEY (id_pokemon) REFERENCES pokemon(id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS batalha (
    id CHAR(36) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    id_player INT UNSIGNED NOT NULL,
    venceu BOOLEAN NOT NULL CHECK (venceu IN (0, 1)),
    realizada_em DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX (id_player),
    FOREIGN KEY (id_player) REFERENCES player(id) ON DELETE CASCADE
) ENGINE = InnoDB;
