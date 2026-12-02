package org.example;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class Pokemon {

    private int id;
    private String tipo1;
    private String tipo2;
    private int ataque;
    private int defesa;
    private int ataqueEspecial;
    private int defesaEspecial;
    private int velocidade;
    private String nome;
    private String genero;
    private Integer nivel;
    private Integer vida;
    private Integer vidaAtual;
    private List<Movimento> moveset;
    private Boolean acordado;
    private EstadoEmBatalha estado = new EstadoEmBatalha();

    public Pokemon() {

    }

    public Pokemon(String genero, String nome, Integer nivel, List<Movimento> moveset, Integer vida) {
        this.genero = genero;
        this.nome = nome;
        this.nivel = nivel;
        this.moveset = moveset;
        this.vida = vida;
        this.vidaAtual = vida;
        this.acordado = true;
    }

    public boolean acertou(Movimento movimento) {
        return acertou(movimento, 1.0);
    }

    boolean acertou(Movimento movimento, double multiplicador) {
        int precisao = movimento.getAccuracy();
        return precisao == 0 || ThreadLocalRandom.current().nextDouble(100) < precisao * multiplicador;
    }

    EstadoEmBatalha estado() {
        return estado;
    }

    void restaurarParaBatalha() {
        vidaAtual = vida;
        acordado = true;
        estado = new EstadoEmBatalha();
    }

    public void apanhar(Integer dano) {
        vidaAtual = Math.max(0, vidaAtual - dano);
        if (vidaAtual == 0) {
            desmaiar();
        }
    }

    public void curar(Integer cura) {
        if (acordado) {
            vidaAtual = Math.min(vida, vidaAtual + cura);
        }
    }

    public void desmaiar() {
        this.acordado = false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTipo1() {
        return tipo1;
    }

    public String getTipo2() {
        return tipo2;
    }

    public void setTipos(String tipo1, String tipo2) {
        this.tipo1 = tipo1;
        this.tipo2 = tipo2;
    }

    public void setAtributos(int ataque, int defesa, int ataqueEspecial, int defesaEspecial, int velocidade) {
        this.ataque = ataque;
        this.defesa = defesa;
        this.ataqueEspecial = ataqueEspecial;
        this.defesaEspecial = defesaEspecial;
        this.velocidade = velocidade;
    }

    public int ataqueDo(Movimento movimento) {
        return movimento.isEspecial() ? ataqueEspecial : ataque;
    }

    public int defesaContra(Movimento movimento) {
        return movimento.isEspecial() ? defesaEspecial : defesa;
    }

    public int getVelocidade() {
        return velocidade;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public Integer getNivel() {
        return nivel;
    }

    public void setNivel(Integer nivel) {
        this.nivel = nivel;
    }

    public Integer getVida() {
        return vida;
    }

    public void setVida(Integer vida) {
        this.vida = vida;
    }

    public Integer getVidaAtual() {
        return vidaAtual;
    }

    public void setVidaAtual(Integer vidaAtual) {
        this.vidaAtual = vidaAtual;
    }

    public List<Movimento> getMoveset() {
        return moveset;
    }

    public void setMoveset(List<Movimento> moveset) {
        this.moveset = moveset;
    }

    public Boolean getAcordado() {
        return acordado;
    }

    public void setAcordado(Boolean acordado) {
        this.acordado = acordado;
    }
}
