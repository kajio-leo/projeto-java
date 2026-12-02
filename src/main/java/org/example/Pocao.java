package org.example;

import org.example.Exceptions.AcaoInvalidaException;

public class Pocao extends Item{

    private Integer valorCura;

    public Pocao(String nome, Integer preco, Integer quantidade, Integer valorCura) {
        super(nome, preco, quantidade);
        this.valorCura = valorCura;
    }

    @Override
    public void usarUm(Pokemon pokemon) throws AcaoInvalidaException {
        if (getQuantidade() <= 0) {
            throw new AcaoInvalidaException("As poções acabaram.");
        }
        if (!pokemon.getAcordado()) {
            throw new AcaoInvalidaException("Um Pokémon desmaiado não pode usar poção.");
        }
        if (pokemon.getVidaAtual().equals(pokemon.getVida())) {
            throw new AcaoInvalidaException("O HP já está cheio.");
        }
        pokemon.curar(valorCura);
        super.setQuantidade(super.getQuantidade() - 1);
    }

    public Integer getValorCura() {
        return valorCura;
    }

    public void setValorCura(Integer valorCura) {
        this.valorCura = valorCura;
    }

    @Override
    public String toString() {
        return "Pocao{" +
                "valorCura=" + valorCura +
                '}';
    }
}
