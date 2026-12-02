package org.example;

public class Movimento {

    private int id;
    private boolean especial;
    private boolean disponivel = true;
    private String nome;
    private String tipo;
    private Integer dano;
    private Integer accuracy;

    public Movimento() {

    }

    public Movimento(String nome, String tipo, Integer dano, Integer accuracy) {
        this.nome = nome;
        this.tipo = tipo;
        this.dano = dano;
        this.accuracy = accuracy;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public boolean isEspecial() {
        return especial;
    }

    public void setEspecial(boolean especial) {
        this.especial = especial;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    EfeitoMovimento efeito() {
        return switch (id) {
            case 69, 101 -> EfeitoMovimento.DANO_NIVEL;
            case 49 -> EfeitoMovimento.DANO_20;
            case 82 -> EfeitoMovimento.DANO_40;
            case 175 -> EfeitoMovimento.DANO_POR_HP;
            case 105, 135, 208, 234, 235, 236, 303 -> EfeitoMovimento.CURA;
            case 106, 110, 111 -> EfeitoMovimento.AUMENTAR_DEFESA;
            case 112, 151 -> EfeitoMovimento.AUMENTAR_MUITO_DEFESA;
            case 39, 43 -> EfeitoMovimento.REDUZIR_DEFESA;
            case 103 -> EfeitoMovimento.REDUZIR_MUITO_DEFESA;
            case 97 -> EfeitoMovimento.AUMENTAR_VELOCIDADE;
            case 81 -> EfeitoMovimento.REDUZIR_VELOCIDADE;
            case 108 -> EfeitoMovimento.REDUZIR_PRECISAO;
            case 107 -> EfeitoMovimento.AUMENTAR_EVASAO;
            case 230 -> EfeitoMovimento.REDUZIR_EVASAO;
            case 47, 79, 95 -> EfeitoMovimento.SONO;
            case 78, 86 -> EfeitoMovimento.PARALISIA;
            case 48, 109 -> EfeitoMovimento.CONFUSAO;
            case 50 -> EfeitoMovimento.BLOQUEIO;
            case 118 -> EfeitoMovimento.SORTEAR_GOLPE;
            case 150 -> EfeitoMovimento.SEM_EFEITO;
            case 316 -> EfeitoMovimento.IDENTIFICAR;
            default -> disponivel ? EfeitoMovimento.DANO : EfeitoMovimento.INDISPONIVEL;
        };
    }

    boolean causaDano() {
        return efeito().causaDano();
    }

    String descrever() {
        EfeitoMovimento efeito = efeito();
        return efeito == EfeitoMovimento.DANO ? "Potência " + dano : efeito.descricao();
    }

    public String getNome() {
        return nome;
    }

    public String getTipo() {
        return tipo;
    }

    public Integer getDano() {
        return dano;
    }

    public Integer getAccuracy() {
        return accuracy;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setDano(Integer dano) {
        this.dano = dano;
    }

    public void setAccuracy(Integer accuracy) {
        this.accuracy = accuracy;
    }
}
