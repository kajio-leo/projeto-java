package org.example;

import java.util.EnumMap;
import java.util.Map;

final class EstadoEmBatalha {
    enum Atributo {
        DEFESA("A defesa"), VELOCIDADE("A velocidade"), PRECISAO("A precisão"), EVASAO("A evasão");

        final String nome;

        Atributo(String nome) {
            this.nome = nome;
        }
    }

    private final Map<Atributo, Integer> etapas = new EnumMap<>(Atributo.class);
    int curasRestantes = 5;
    int turnosSono;
    int turnosConfusao;
    boolean paralisado;
    boolean identificado;
    Movimento ultimoGolpe;
    Movimento golpeBloqueado;
    int turnosBloqueio;

    int etapa(Atributo atributo) {
        return etapas.getOrDefault(atributo, 0);
    }

    String alterar(Atributo atributo, int variacao, String pokemon) {
        int antes = etapa(atributo);
        int depois = Math.clamp(antes + variacao, -6, 6);
        if (antes == depois) {
            return atributo.nome + " de " + pokemon + " chegou ao limite.";
        }
        etapas.put(atributo, depois);
        return atributo.nome + " de " + pokemon + (variacao > 0 ? " subiu." : " caiu.");
    }

    static double multiplicador(int etapa, int base) {
        return etapa >= 0 ? (double) (base + etapa) / base : (double) base / (base - etapa);
    }

    void limparAoSair() {
        etapas.clear();
        turnosConfusao = 0;
        identificado = false;
        ultimoGolpe = null;
        golpeBloqueado = null;
        turnosBloqueio = 0;
    }
}
