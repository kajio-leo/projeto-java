package org.example;

import org.example.Exceptions.AcaoInvalidaException;

public abstract class Item {

    private String nome;
    private Integer preco;
    private Integer quantidade;

    public Item(String nome, Integer preco, Integer quantidade) {
        this.nome = nome;
        this.preco = preco;
        this.quantidade = quantidade;
    }

    public abstract void usarUm(Pokemon pokemon) throws AcaoInvalidaException;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getPreco() {
        return preco;
    }

    public void setPreco(Integer preco) {
        this.preco = preco;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }
}
