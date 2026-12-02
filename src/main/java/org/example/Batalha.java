package org.example;

import org.example.Exceptions.AcaoInvalidaException;
import org.example.Exceptions.EquipeInvalidaException;
import org.example.EstadoEmBatalha.Atributo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;

public class Batalha {

    public static final int TAMANHO_EQUIPE = 6;
    private static final int ID_STRUGGLE = 165;
    private final List<Pokemon> equipeJogador;
    private final List<Pokemon> equipeBot;
    private final Map<String, Integer> vantagens;
    private final Movimento struggle;
    private final Pocao pocaoJogador = new Pocao("Poção", 0, 2, 60);
    private final Pocao pocaoBot = new Pocao("Poção", 0, 2, 60);
    private int indiceJogador;
    private int indiceBot;
    private Boolean vitoria;

    public Batalha(List<Pokemon> equipeJogador, List<Pokemon> equipeBot,
                   Map<String, Integer> vantagens, Movimento struggle) throws EquipeInvalidaException {
        if (equipeJogador.size() != TAMANHO_EQUIPE || equipeBot.size() != TAMANHO_EQUIPE) {
            throw new EquipeInvalidaException("Cada time precisa ter seis Pokémon para batalhar.");
        }
        this.equipeJogador = List.copyOf(equipeJogador);
        this.equipeBot = List.copyOf(equipeBot);
        this.vantagens = vantagens;
        this.struggle = struggle;
    }

    public List<String> atacar(Movimento movimento) throws AcaoInvalidaException {
        verificarTurno();
        Pokemon jogador = getPokemonJogador();
        Pokemon bot = getPokemonBot();
        boolean usouStruggle = movimento == struggle && precisaStruggle(jogador, bot);
        if (!usouStruggle && !jogador.getMoveset().contains(movimento)) {
            throw new AcaoInvalidaException("Escolha um golpe disponível.");
        }

        List<String> mensagens = new ArrayList<>();
        if (botDeveCurar()) {
            curar(bot, pocaoBot, mensagens);
            atacar(jogador, movimento, bot, mensagens);
        } else {
            Movimento golpeBot = sortearGolpe(bot, jogador);
            if (jogadorAtacaPrimeiro(jogador, bot)) {
                atacar(jogador, movimento, bot, mensagens);
                if (bot.getAcordado() && jogador.getAcordado()) {
                    atacar(bot, golpeBot, jogador, mensagens);
                }
            } else {
                atacar(bot, golpeBot, jogador, mensagens);
                if (jogador.getAcordado() && bot.getAcordado()) {
                    atacar(jogador, movimento, bot, mensagens);
                }
            }
        }
        atualizarBatalha(mensagens);
        return mensagens;
    }

    public List<String> usarPocao() throws AcaoInvalidaException {
        verificarTurno();
        List<String> mensagens = new ArrayList<>();
        curar(getPokemonJogador(), pocaoJogador, mensagens);
        agirComoBot(mensagens);
        atualizarBatalha(mensagens);
        return mensagens;
    }

    public List<String> trocarPokemon(Pokemon substituto) throws AcaoInvalidaException {
        if (terminou() || !opcoesDeTroca().contains(substituto)) {
            throw new AcaoInvalidaException("Escolha um Pokémon disponível para a troca.");
        }
        boolean trocaObrigatoria = !getPokemonJogador().getAcordado();
        getPokemonJogador().estado().limparAoSair();
        indiceJogador = equipeJogador.indexOf(substituto);
        List<String> mensagens = new ArrayList<>();
        mensagens.add("Seu time enviou " + substituto.getNome() + ".");
        if (!trocaObrigatoria) {
            agirComoBot(mensagens);
            atualizarBatalha(mensagens);
        }
        return mensagens;
    }

    private void verificarTurno() throws AcaoInvalidaException {
        if (terminou()) {
            throw new AcaoInvalidaException("A batalha terminou.");
        }
        if (!getPokemonJogador().getAcordado()) {
            throw new AcaoInvalidaException("Escolha um substituto para continuar.");
        }
    }

    private void agirComoBot(List<String> mensagens) throws AcaoInvalidaException {
        Pokemon bot = getPokemonBot();
        if (botDeveCurar()) {
            curar(bot, pocaoBot, mensagens);
        } else {
            Pokemon jogador = getPokemonJogador();
            atacar(bot, sortearGolpe(bot, jogador), jogador, mensagens);
        }
    }

    private boolean botDeveCurar() {
        Pokemon bot = getPokemonBot();
        return pocaoBot.getQuantidade() > 0 && bot.getVidaAtual() * 10 < bot.getVida() * 3;
    }

    private void curar(Pokemon pokemon, Pocao pocao, List<String> mensagens) throws AcaoInvalidaException {
        int antes = pokemon.getVidaAtual();
        pocao.usarUm(pokemon);
        mensagens.add(pokemon.getNome() + " usou uma poção e recuperou "
                + (pokemon.getVidaAtual() - antes) + " HP.");
    }

    private boolean jogadorAtacaPrimeiro(Pokemon jogador, Pokemon bot) {
        int velocidadeJogador = velocidadeEmCombate(jogador);
        int velocidadeBot = velocidadeEmCombate(bot);
        if (velocidadeJogador == velocidadeBot) {
            return ThreadLocalRandom.current().nextBoolean();
        }
        return velocidadeJogador > velocidadeBot;
    }

    private int velocidadeEmCombate(Pokemon pokemon) {
        EstadoEmBatalha estado = pokemon.estado();
        double fator = EstadoEmBatalha.multiplicador(estado.etapa(Atributo.VELOCIDADE), 2);
        return (int) (pokemon.getVelocidade() * fator) / (estado.paralisado ? 4 : 1);
    }

    private Movimento sortearGolpe(Pokemon atacante, Pokemon alvo) {
        if (precisaStruggle(atacante, alvo)) {
            return struggle;
        }
        List<Movimento> golpes = atacante.getMoveset();
        return golpes.get(ThreadLocalRandom.current().nextInt(golpes.size()));
    }

    private boolean precisaStruggle(Pokemon atacante, Pokemon alvo) {
        return atacante.getMoveset().stream()
                .noneMatch(golpe -> golpe.causaDano() && efetividade(golpe, alvo) > 0);
    }

    private void atacar(Pokemon atacante, Movimento golpe, Pokemon alvo, List<String> mensagens) {
        EstadoEmBatalha estado = atacante.estado();
        if (estado.turnosSono > 0) {
            estado.turnosSono--;
            mensagens.add(atacante.getNome() + " está dormindo.");
            if (estado.turnosSono == 0) {
                mensagens.add(atacante.getNome() + " acordou.");
            }
            return;
        }
        if (estado.paralisado && ThreadLocalRandom.current().nextInt(4) == 0) {
            mensagens.add(atacante.getNome() + " está paralisado e perdeu o turno.");
            return;
        }
        if (estado.turnosConfusao > 0) {
            estado.turnosConfusao--;
            if (ThreadLocalRandom.current().nextBoolean()) {
                atacante.apanhar(Math.max(1, atacante.getVida() / 8));
                mensagens.add(atacante.getNome() + " se machucou na confusão.");
                return;
            }
        }
        if (estado.turnosBloqueio > 0) {
            estado.turnosBloqueio--;
            if (estado.golpeBloqueado == golpe) {
                mensagens.add(golpe.getNome() + " de " + atacante.getNome() + " está bloqueado.");
                return;
            }
        }
        estado.ultimoGolpe = golpe;
        executarGolpe(atacante, golpe, alvo, mensagens);
    }

    private void executarGolpe(Pokemon atacante, Movimento golpe, Pokemon alvo, List<String> mensagens) {
        String ataque = atacante.getNome() + " usou " + golpe.getNome();
        int evasao = alvo.estado().etapa(Atributo.EVASAO);
        if (alvo.estado().identificado) {
            evasao = Math.min(0, evasao);
        }
        int etapa = Math.clamp(atacante.estado().etapa(Atributo.PRECISAO) - evasao, -6, 6);
        if (!atacante.acertou(golpe, EstadoEmBatalha.multiplicador(etapa, 3))) {
            mensagens.add(ataque + " e errou.");
            return;
        }
        if (!golpe.causaDano()) {
            mensagens.add(ataque + ".");
            aplicarApoio(atacante, golpe, alvo, mensagens);
            return;
        }
        double tipo = efetividade(golpe, alvo);
        if (tipo == 0) {
            mensagens.add(ataque + " e acertou. " + alvo.getNome() + " é imune.");
            return;
        }

        EfeitoMovimento efeito = golpe.efeito();
        int dano = switch (efeito) {
            case DANO_NIVEL -> atacante.getNivel();
            case DANO_20 -> 20;
            case DANO_40 -> 40;
            case DANO_POR_HP -> calcularDano(atacante, golpe, alvo, tipo, potenciaFlail(atacante));
            default -> calcularDano(atacante, golpe, alvo, tipo, golpe.getDano());
        };
        int antes = alvo.getVidaAtual();
        alvo.apanhar(dano);
        mensagens.add(ataque + " e acertou. " + alvo.getNome() + " perdeu "
                + (antes - alvo.getVidaAtual()) + " HP.");
        if (efeito == EfeitoMovimento.DANO || efeito == EfeitoMovimento.DANO_POR_HP) {
            if (tipo > 1) {
                mensagens.add("Foi supereficaz!");
            } else if (tipo < 1) {
                mensagens.add("Foi pouco eficaz.");
            }
        }
    }

    private int calcularDano(Pokemon atacante, Movimento golpe, Pokemon alvo, double tipo, int potencia) {
        boolean mesmoTipo = golpe.getId() != ID_STRUGGLE
                && (golpe.getTipo().equals(atacante.getTipo1()) || golpe.getTipo().equals(atacante.getTipo2()));
        double bonusTipo = mesmoTipo ? 1.5 : 1.0;
        double sorte = ThreadLocalRandom.current().nextInt(85, 101) / 100.0;
        int defesa = alvo.defesaContra(golpe);
        if (!golpe.isEspecial()) {
            defesa = Math.max(1, (int) (defesa * EstadoEmBatalha.multiplicador(alvo.estado().etapa(Atributo.DEFESA), 2)));
        }
        int base = (2 * atacante.getNivel() / 5 + 2) * potencia * atacante.ataqueDo(golpe) / defesa / 50 + 2;
        return Math.max(1, (int) (base * tipo * bonusTipo * sorte));
    }

    private void aplicarApoio(Pokemon atacante, Movimento golpe, Pokemon alvo, List<String> mensagens) {
        EstadoEmBatalha origem = atacante.estado();
        EstadoEmBatalha destino = alvo.estado();
        String nome = atacante.getNome();
        String nomeAlvo = alvo.getNome();
        String resultado = switch (golpe.efeito()) {
            case CURA -> recuperarHp(atacante);
            case AUMENTAR_DEFESA -> origem.alterar(Atributo.DEFESA, 1, nome);
            case AUMENTAR_MUITO_DEFESA -> origem.alterar(Atributo.DEFESA, 2, nome);
            case REDUZIR_DEFESA -> destino.alterar(Atributo.DEFESA, -1, nomeAlvo);
            case REDUZIR_MUITO_DEFESA -> destino.alterar(Atributo.DEFESA, -2, nomeAlvo);
            case AUMENTAR_VELOCIDADE -> origem.alterar(Atributo.VELOCIDADE, 2, nome);
            case REDUZIR_VELOCIDADE -> destino.alterar(Atributo.VELOCIDADE, -1, nomeAlvo);
            case REDUZIR_PRECISAO -> destino.alterar(Atributo.PRECISAO, -1, nomeAlvo);
            case AUMENTAR_EVASAO -> origem.alterar(Atributo.EVASAO, 1, nome);
            case REDUZIR_EVASAO -> destino.alterar(Atributo.EVASAO, -1, nomeAlvo);
            case SONO -> aplicarCondicao(alvo, true);
            case PARALISIA -> golpe.getTipo().equals("electric") && efetividade(golpe, alvo) == 0
                    ? nomeAlvo + " é imune." : aplicarCondicao(alvo, false);
            case CONFUSAO -> {
                if (destino.turnosConfusao > 0) {
                    yield nomeAlvo + " já está confuso.";
                }
                destino.turnosConfusao = 2;
                yield nomeAlvo + " ficou confuso.";
            }
            case BLOQUEIO -> {
                if (destino.ultimoGolpe == null || destino.turnosBloqueio > 0 || destino.ultimoGolpe == struggle) {
                    yield "Nenhum golpe pôde ser bloqueado.";
                }
                destino.golpeBloqueado = destino.ultimoGolpe;
                destino.turnosBloqueio = 2;
                yield destino.golpeBloqueado.getNome() + " foi bloqueado.";
            }
            case IDENTIFICAR -> {
                destino.identificado = true;
                yield nomeAlvo + " foi identificado.";
            }
            case SORTEAR_GOLPE -> {
                List<Movimento> opcoes = Stream.concat(atacante.getMoveset().stream(), alvo.getMoveset().stream())
                        .filter(Movimento::causaDano)
                        .toList();
                Movimento sorteado = opcoes.isEmpty() ? struggle
                        : opcoes.get(ThreadLocalRandom.current().nextInt(opcoes.size()));
                executarGolpe(atacante, sorteado, alvo, mensagens);
                yield null;
            }
            default -> "Nada aconteceu.";
        };
        if (resultado != null) {
            mensagens.add(resultado);
        }
    }

    private String recuperarHp(Pokemon pokemon) {
        EstadoEmBatalha estado = pokemon.estado();
        if (estado.curasRestantes == 0) {
            return pokemon.getNome() + " esgotou as curas desse tipo.";
        }
        int antes = pokemon.getVidaAtual();
        if (antes == pokemon.getVida()) {
            return "O HP de " + pokemon.getNome() + " já está cheio.";
        }
        pokemon.curar(Math.max(1, pokemon.getVida() / 2));
        estado.curasRestantes--;
        return pokemon.getNome() + " recuperou " + (pokemon.getVidaAtual() - antes) + " HP.";
    }

    private String aplicarCondicao(Pokemon pokemon, boolean sono) {
        EstadoEmBatalha estado = pokemon.estado();
        if (estado.turnosSono > 0 || estado.paralisado) {
            return pokemon.getNome() + " já tem uma condição de status.";
        }
        if (sono) {
            estado.turnosSono = 2;
            return pokemon.getNome() + " pegou no sono.";
        }
        estado.paralisado = true;
        return pokemon.getNome() + " ficou paralisado.";
    }

    private int potenciaFlail(Pokemon pokemon) {
        int hp = pokemon.getVidaAtual() * 48 / pokemon.getVida();
        return switch (hp) {
            case 0, 1 -> 200;
            case 2, 3, 4 -> 150;
            case 5, 6, 7, 8, 9 -> 100;
            case 10, 11, 12, 13, 14, 15, 16 -> 80;
            default -> hp <= 32 ? 40 : 20;
        };
    }

    private double efetividade(Movimento golpe, Pokemon alvo) {
        if (golpe.getId() == ID_STRUGGLE) {
            return 1.0;
        }
        return vantagemContraTipo(golpe, alvo, alvo.getTipo1()) * vantagemContraTipo(golpe, alvo, alvo.getTipo2());
    }

    private double vantagemContraTipo(Movimento golpe, Pokemon alvo, String tipoAlvo) {
        if (tipoAlvo == null || (alvo.estado().identificado && tipoAlvo.equals("ghost")
                && (golpe.getTipo().equals("normal") || golpe.getTipo().equals("fighting")))) {
            return 1.0;
        }
        return vantagens.getOrDefault(golpe.getTipo() + ":" + tipoAlvo, 100) / 100.0;
    }

    private void atualizarBatalha(List<String> mensagens) {
        if (!getPokemonBot().getAcordado()) {
            mensagens.add("O " + getPokemonBot().getNome() + " adversário desmaiou.");
            if (indiceBot == equipeBot.size() - 1) {
                vitoria = true;
                mensagens.add("Você venceu!");
            } else {
                indiceBot++;
                mensagens.add("O adversário enviou " + getPokemonBot().getNome() + ".");
            }
        }
        if (!getPokemonJogador().getAcordado()) {
            mensagens.add("Seu " + getPokemonJogador().getNome() + " desmaiou.");
            if (opcoesDeTroca().isEmpty()) {
                vitoria = false;
                mensagens.add("Você perdeu.");
            } else {
                mensagens.add("Use Trocar Pokémon para continuar.");
            }
        }
    }

    public Pokemon getPokemonJogador() {
        return equipeJogador.get(indiceJogador);
    }

    public Pokemon getPokemonBot() {
        return equipeBot.get(indiceBot);
    }

    public List<Movimento> getGolpesJogador() {
        List<Movimento> golpes = getPokemonJogador().getMoveset();
        return golpes.isEmpty() ? List.of(struggle) : golpes;
    }

    Movimento golpeEmergencialJogador() {
        if (!getPokemonJogador().getMoveset().isEmpty() && precisaStruggle(getPokemonJogador(), getPokemonBot())) {
            return struggle;
        }
        return null;
    }

    public List<Pokemon> opcoesDeTroca() {
        return equipeJogador.stream()
                .filter(pokemon -> pokemon != getPokemonJogador() && pokemon.getAcordado())
                .toList();
    }

    public int getRestantesJogador() {
        return (int) equipeJogador.stream().filter(Pokemon::getAcordado).count();
    }

    public int getRestantesBot() {
        return equipeBot.size() - indiceBot - (getPokemonBot().getAcordado() ? 0 : 1);
    }

    public int getPocoesJogador() {
        return pocaoJogador.getQuantidade();
    }

    public boolean terminou() {
        return vitoria != null;
    }

    public boolean venceu() {
        return Boolean.TRUE.equals(vitoria);
    }
}
