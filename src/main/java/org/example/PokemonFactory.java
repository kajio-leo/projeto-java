package org.example;

import org.example.Exceptions.PokemonNaoEncontradoException;

import java.util.List;

public class PokemonFactory {

    private final PokemonDao dao;
    private final MovimentoDao daoMov;

    public PokemonFactory(PokemonDao dao, MovimentoDao daoMov) {
        this.dao = dao;
        this.daoMov = daoMov;
    }

    public Pokemon criarPokemon(String nome) throws PokemonNaoEncontradoException {
        Pokemon pokemon = dao.buscarAtributos(nome);
        prepararParaBatalha(pokemon);
        return pokemon;
    }

    public void prepararParaBatalha(Pokemon pokemon) {
        List<Movimento> movimentos = daoMov.buscarGolpesPorNivel(pokemon.getId(), pokemon.getNivel());
        pokemon.setMoveset(List.copyOf(movimentos));
        pokemon.restaurarParaBatalha();
    }
}
