package org.example;

public class StatusHealer extends Item{

    private String efeito;

    public StatusHealer(String nome, Integer preco, Integer quantidade, String efeito) {
        super(nome, preco, quantidade);
        this.efeito = efeito;
    }

    @Override
    public void usarUm(Pokemon pokemon) {

    }

    public String getEfeito() {
        return efeito;
    }

    public void setEfeito(String efeito) {
        this.efeito = efeito;
    }
}
