package org.example.Exceptions;

public class PokemonNaoEncontradoException extends RegraDoJogoException {
    public PokemonNaoEncontradoException(String nome) {
        super("Pokémon não encontrado: " + nome);
    }
}
