package org.example;

import org.example.Exceptions.AcaoInvalidaException;

import java.util.List;

public class Player {

    private long id;
    private String nome;
    private List<Pokemon> time = List.of();
    private List<Item> itens = List.of();
    private Integer partidas;
    private Integer vitorias;

    public Player() {

    }

    public void usarItem(Pokemon alvo, String item) throws AcaoInvalidaException {
        for (Item it : itens) {
            if (it.getNome().equals(item)) {
                it.usarUm(alvo);
                return;
            }
        }
        throw new AcaoInvalidaException("Item indisponível.");
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public List<Pokemon> getTime() {
        return time;
    }

    public void setTime(List<Pokemon> time) {
        this.time = time;
    }

    public List<Item> getItens() {
        return itens;
    }

    public void setItens(List<Item> itens) {
        this.itens = itens;
    }

    public Integer getPartidas() {
        return partidas;
    }

    public void setPartidas(Integer partidas) {
        this.partidas = partidas;
    }

    public Integer getVitorias() {
        return vitorias;
    }

    public void setVitorias(Integer vitorias) {
        this.vitorias = vitorias;
    }
}
