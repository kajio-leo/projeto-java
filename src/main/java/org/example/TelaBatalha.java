package org.example;

import org.example.Exceptions.AcaoInvalidaException;
import org.springframework.dao.DataAccessException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.UUID;

class TelaBatalha extends JPanel {

    private final Batalha batalha;
    private final PlayerDao playerDao;
    private final long idPlayer;
    private final Runnable voltar;
    private final UUID idBatalha = UUID.randomUUID();
    private final Arena arena = new Arena();
    private final JPanel golpes = new JPanel(new GridLayout(2, 2, 6, 6));
    private final JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
    private final JTextArea mensagens = new JTextArea(5, 40);
    private boolean resultadoSalvo;

    TelaBatalha(Batalha batalha, PlayerDao playerDao, long idPlayer, Runnable voltar) {
        super(new BorderLayout(8, 8));
        this.batalha = batalha;
        this.playerDao = playerDao;
        this.idPlayer = idPlayer;
        this.voltar = voltar;

        setBackground(Arena.CREME);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        golpes.setOpaque(false);
        acoes.setOpaque(false);
        JPanel controles = new JPanel(new BorderLayout(0, 8));
        controles.setOpaque(false);
        JPanel botoes = new JPanel(new BorderLayout(8, 0));
        botoes.setOpaque(false);
        botoes.add(golpes, BorderLayout.CENTER);
        botoes.add(acoes, BorderLayout.EAST);
        mensagens.setEditable(false);
        mensagens.setLineWrap(true);
        mensagens.setWrapStyleWord(true);
        mensagens.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        controles.add(new JScrollPane(mensagens), BorderLayout.CENTER);
        controles.add(botoes, BorderLayout.SOUTH);
        add(arena, BorderLayout.CENTER);
        add(controles, BorderLayout.SOUTH);

        escrever(List.of("Seu time enviou " + batalha.getPokemonJogador().getNome() + ".",
                "O adversário enviou " + batalha.getPokemonBot().getNome() + "."));
        atualizarTela();
    }

    private void atualizarTela() {
        arena.atualizar(batalha);
        golpes.removeAll();
        acoes.removeAll();

        if (batalha.terminou()) {
            if (resultadoSalvo) {
                acoes.add(botao("Voltar ao time", Arena.LARANJA, voltar));
            } else {
                acoes.add(botao("Tentar salvar novamente", Arena.LARANJA, this::salvarResultado));
            }
        } else {
            boolean podeAgir = batalha.getPokemonJogador().getAcordado();
            if (podeAgir) {
                for (Movimento golpe : batalha.getGolpesJogador()) {
                    golpes.add(botaoGolpe(golpe));
                }
                Movimento emergencial = batalha.golpeEmergencialJogador();
                if (emergencial != null) {
                    acoes.add(botaoGolpe(emergencial));
                }
            } else {
                golpes.add(new JLabel("Escolha um Pokémon para continuar."));
            }

            JButton pocao = botao("Poção (" + batalha.getPocoesJogador() + ")", Arena.LARANJA,
                    () -> executar(batalha::usarPocao));
            pocao.setEnabled(podeAgir && batalha.getPocoesJogador() > 0
                    && batalha.getPokemonJogador().getVidaAtual() < batalha.getPokemonJogador().getVida());
            pocao.setToolTipText("Recupera até 60 HP e usa seu turno.");
            JButton troca = botao("Trocar Pokémon", Arena.CREME, this::escolherTroca);
            troca.setEnabled(!batalha.opcoesDeTroca().isEmpty());
            acoes.add(pocao);
            acoes.add(troca);
        }

        revalidate();
        repaint();
    }

    private JButton botao(String texto, Color cor, Runnable acao) {
        JButton botao = new JButton(texto);
        botao.setBackground(cor);
        botao.setForeground(Arena.VERDE_ESCURO);
        botao.addActionListener(evento -> acao.run());
        return botao;
    }

    private JButton botaoGolpe(Movimento golpe) {
        JButton botao = botao(golpe.getNome(), new Color(0xCBE2AD),
                () -> executar(() -> batalha.atacar(golpe)));
        botao.setToolTipText(golpe.descrever() + "  ·  Precisão "
                + (golpe.getAccuracy() == 0 ? 100 : golpe.getAccuracy()) + "%");
        return botao;
    }

    private void escolherTroca() {
        List<Pokemon> opcoes = batalha.opcoesDeTroca();
        String[] nomes = opcoes.stream()
                .map(p -> p.getNome() + "  ·  HP " + p.getVidaAtual() + "/" + p.getVida())
                .toArray(String[]::new);
        Object escolha = JOptionPane.showInputDialog(this, "Quem vai entrar?", "Trocar Pokémon",
                JOptionPane.PLAIN_MESSAGE, null, nomes, nomes[0]);
        if (escolha != null) {
            int posicao = List.of(nomes).indexOf(escolha);
            executar(() -> batalha.trocarPokemon(opcoes.get(posicao)));
        }
    }

    private void executar(Turno turno) {
        try {
            escrever(turno.jogar());
            if (batalha.terminou()) {
                salvarResultado();
            } else {
                atualizarTela();
            }
        } catch (AcaoInvalidaException e) {
            escrever(List.of(e.getMessage()));
        }
    }

    private void escrever(List<String> linhas) {
        mensagens.append(String.join("\n", linhas) + "\n");
        mensagens.setCaretPosition(mensagens.getDocument().getLength());
    }

    private void salvarResultado() {
        try {
            playerDao.registrarBatalha(idPlayer, idBatalha, batalha.venceu());
            resultadoSalvo = true;
            escrever(List.of("Resultado salvo."));
        } catch (DataAccessException e) {
            escrever(List.of("Falha ao salvar. Verifique a conexão com o MySQL e tente novamente."));
        }
        atualizarTela();
    }

    @FunctionalInterface
    private interface Turno {
        List<String> jogar() throws AcaoInvalidaException;
    }
}
