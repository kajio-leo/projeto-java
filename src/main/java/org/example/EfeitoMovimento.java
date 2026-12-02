package org.example;

enum EfeitoMovimento {
    DANO(true, "Causa dano"),
    DANO_NIVEL(true, "Dano fixo igual ao nível"),
    DANO_20(true, "Dano fixo de 20 HP"),
    DANO_40(true, "Dano fixo de 40 HP"),
    DANO_POR_HP(true, "A potência aumenta quando o HP está baixo"),
    CURA(false, "Recupera até metade do HP, até cinco vezes na batalha"),
    AUMENTAR_DEFESA(false, "Aumenta a defesa física"),
    AUMENTAR_MUITO_DEFESA(false, "Aumenta bastante a defesa física"),
    REDUZIR_DEFESA(false, "Reduz a defesa física do alvo"),
    REDUZIR_MUITO_DEFESA(false, "Reduz bastante a defesa física do alvo"),
    AUMENTAR_VELOCIDADE(false, "Aumenta a velocidade"),
    REDUZIR_VELOCIDADE(false, "Reduz a velocidade do alvo"),
    REDUZIR_PRECISAO(false, "Reduz a precisão do alvo"),
    AUMENTAR_EVASAO(false, "Aumenta a evasão"),
    REDUZIR_EVASAO(false, "Reduz a evasão do alvo"),
    SONO(false, "Faz o alvo dormir"),
    PARALISIA(false, "Paralisa o alvo"),
    CONFUSAO(false, "Deixa o alvo confuso"),
    BLOQUEIO(false, "Bloqueia temporariamente o último golpe do alvo"),
    SORTEAR_GOLPE(false, "Sorteia um ataque entre os Pokémon em campo"),
    SEM_EFEITO(false, "Usa o turno sem causar dano"),
    IDENTIFICAR(false, "Anula o bônus de evasão e a imunidade de Fantasma a Normal e Lutador"),
    INDISPONIVEL(false, "Indisponível");

    private final boolean causaDano;
    private final String descricao;

    EfeitoMovimento(boolean causaDano, String descricao) {
        this.causaDano = causaDano;
        this.descricao = descricao;
    }

    boolean causaDano() {
        return causaDano;
    }

    String descricao() {
        return descricao;
    }
}
