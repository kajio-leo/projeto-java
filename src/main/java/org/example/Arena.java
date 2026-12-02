package org.example;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

class Arena extends JPanel {

    static final Color CREME = new Color(0xFFF6DC);
    static final Color VERDE_ESCURO = new Color(0x29463A);
    static final Color LARANJA = new Color(0xEFA46D);
    private final Path pastaSprites = Path.of(System.getenv().getOrDefault("POKEMON_SPRITES_DIR", "sprites"));
    private final PainelHp barraBot = new PainelHp();
    private final PainelHp barraJogador = new PainelHp();
    private int idBot;
    private int idJogador;
    private BufferedImage figuraBot;
    private BufferedImage figuraJogador;

    Arena() {
        super(new GridBagLayout());
        setPreferredSize(new Dimension(730, 315));

        GridBagConstraints posicao = new GridBagConstraints();
        posicao.weightx = 0.5;
        posicao.weighty = 0.5;
        posicao.insets = new Insets(20, 24, 20, 24);
        posicao.fill = GridBagConstraints.HORIZONTAL;
        posicao.gridx = 0;
        posicao.gridy = 0;
        posicao.anchor = GridBagConstraints.NORTH;
        add(barraBot, posicao);
        posicao.gridx = 1;
        posicao.gridy = 1;
        posicao.anchor = GridBagConstraints.SOUTH;
        add(barraJogador, posicao);
    }

    void atualizar(Batalha batalha) {
        Pokemon bot = batalha.getPokemonBot();
        Pokemon jogador = batalha.getPokemonJogador();
        barraBot.atualizar(bot, "Adversário", batalha.getRestantesBot());
        barraJogador.atualizar(jogador, "Seu time", batalha.getRestantesJogador());
        if (idBot != bot.getId()) {
            figuraBot = carregarFigura(bot, false);
            idBot = bot.getId();
        }
        if (idJogador != jogador.getId()) {
            figuraJogador = carregarFigura(jogador, true);
            idJogador = jogador.getId();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics original) {
        super.paintComponent(original);
        Graphics2D g = (Graphics2D) original.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            int largura = getWidth();
            int altura = getHeight();
            int horizonte = altura * 45 / 100;
            g.setColor(new Color(0xD8EDD4));
            g.fillRect(0, 0, largura, horizonte);
            g.setColor(new Color(0xFFEDB2));
            g.fillOval(largura * 43 / 100, altura / 18, altura / 5, altura / 5);
            g.setColor(new Color(0xAAC695));
            g.fillPolygon(new int[]{0, largura / 4, largura / 2, largura * 3 / 4, largura},
                    new int[]{horizonte, altura / 6, horizonte, altura / 4, horizonte}, 5);
            g.setColor(new Color(0xB9D99F));
            g.fillRect(0, horizonte, largura, altura - horizonte);
            g.setColor(new Color(0xCEE3AB));
            g.fillRect(0, horizonte, largura, altura / 17);
            desenharPlataforma(g, figuraBot, largura * 75 / 100, altura * 45 / 100, altura * 55 / 100);
            desenharPlataforma(g, figuraJogador, largura / 4, altura * 84 / 100, altura * 65 / 100);
        } finally {
            g.dispose();
        }
    }

    private void desenharPlataforma(Graphics2D g, BufferedImage figura, int x, int y, int tamanho) {
        g.setColor(new Color(0x80A775));
        g.fillOval(x - tamanho / 2, y - tamanho / 10, tamanho, tamanho / 5);
        g.setColor(new Color(0xEADA9E));
        g.fillOval(x - tamanho / 2, y - tamanho / 9, tamanho, tamanho / 6);

        if (figura == null) {
            String texto = "Imagem indisponível";
            g.setColor(VERDE_ESCURO);
            g.drawString(texto, x - g.getFontMetrics().stringWidth(texto) / 2, y - tamanho / 7);
            return;
        }

        int limite = tamanho * 9 / 10;
        double escala = (double) limite / Math.max(figura.getWidth(), figura.getHeight());
        int largura = Math.max(1, (int) (figura.getWidth() * escala));
        int altura = Math.max(1, (int) (figura.getHeight() * escala));
        g.drawImage(figura, x - largura / 2, y - altura, largura, altura, null);
    }

    private BufferedImage carregarFigura(Pokemon pokemon, boolean costas) {
        String numero = String.format(Locale.ROOT, "%03d", pokemon.getId());
        String frontal = numero + ".png";
        List<String> arquivos = costas ? List.of(numero + "-costas.png", frontal) : List.of(frontal);
        for (String nome : arquivos) {
            BufferedImage figura = lerArquivo(pastaSprites.resolve(nome));
            if (figura != null) {
                return figura;
            }
        }
        for (String nome : arquivos) {
            BufferedImage figura = lerRecurso(nome);
            if (figura != null) {
                return figura;
            }
        }
        return null;
    }

    private BufferedImage lerArquivo(Path arquivo) {
        if (!Files.isRegularFile(arquivo)) {
            return null;
        }
        try {
            return ImageIO.read(arquivo.toFile());
        } catch (IOException e) {
            return null;
        }
    }

    private BufferedImage lerRecurso(String nome) {
        try (InputStream arquivo = Arena.class.getResourceAsStream("/sprites/" + nome)) {
            return arquivo == null ? null : ImageIO.read(arquivo);
        } catch (IOException e) {
            return null;
        }
    }

    private static class PainelHp extends JPanel {
        private final JLabel nome = new JLabel();
        private final JProgressBar hp = new JProgressBar();
        private final JLabel equipe = new JLabel();

        PainelHp() {
            super(new BorderLayout(0, 3));
            setBackground(CREME);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(VERDE_ESCURO),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            hp.setUI(new BasicProgressBarUI());
            hp.setBackground(new Color(0xE1DAC9));
            hp.setStringPainted(true);
            add(nome, BorderLayout.NORTH);
            add(hp, BorderLayout.CENTER);
            add(equipe, BorderLayout.SOUTH);
        }

        void atualizar(Pokemon pokemon, String lado, int restantes) {
            nome.setText(pokemon.getNome() + "  ·  Nv. " + pokemon.getNivel());
            hp.setMaximum(pokemon.getVida());
            hp.setValue(pokemon.getVidaAtual());
            hp.setString("HP " + pokemon.getVidaAtual() + " / " + pokemon.getVida());
            double percentual = (double) pokemon.getVidaAtual() / pokemon.getVida();
            hp.setForeground(percentual < 0.30 ? new Color(0xD66B56)
                    : percentual < 0.55 ? LARANJA : new Color(0x6CB174));
            equipe.setText(lado + "  ·  " + restantes + " de " + Batalha.TAMANHO_EQUIPE);
        }
    }
}
