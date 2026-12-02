package org.example;

import org.example.Exceptions.CadastroInvalidoException;
import org.example.Exceptions.EquipeInvalidaException;
import org.example.Exceptions.RegraDoJogoException;
import org.springframework.dao.DataAccessException;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

class JanelaJogo extends JFrame {

    private final PokemonDao pokemonDao;
    private final MovimentoDao movimentoDao;
    private final PokemonFactory factory;
    private final PlayerDao playerDao;

    JanelaJogo(ConexaoBd conexao) {
        super("Duelo Pokémon");
        pokemonDao = new PokemonDao(conexao.getTemplate());
        movimentoDao = new MovimentoDao(conexao.getTemplate());
        factory = new PokemonFactory(pokemonDao, movimentoDao);
        playerDao = new PlayerDao(conexao.getTemplate());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent evento) {
                try {
                    conexao.close();
                } catch (SQLException e) {
                    System.err.println("Falha ao fechar a conexão com o MySQL: " + e.getMessage());
                }
            }
        });
        setMinimumSize(new Dimension(730, 505));
        setSize(790, 570);
        setLocationRelativeTo(null);
        mostrarLogin();
    }

    private void mostrarLogin() {
        JTextField email = new JTextField(20);
        JPasswordField senha = new JPasswordField(20);
        JButton entrar = new JButton("Entrar");
        JButton cadastro = new JButton("Criar conta");
        entrar.addActionListener(evento -> executar(() -> {
            char[] digitada = senha.getPassword();
            try {
                mostrarPerfil(playerDao.autenticarPlayer(email.getText(), digitada));
            } finally {
                Arrays.fill(digitada, '\0');
                senha.setText("");
            }
        }));
        cadastro.addActionListener(evento -> mostrarCadastro(email));

        JPanel formulario = new JPanel(new BorderLayout(0, 12));
        formulario.add(new JLabel("Duelo Pokémon"), BorderLayout.NORTH);
        formulario.add(campos(new JLabel("E-mail"), email, new JLabel("Senha"), senha), BorderLayout.CENTER);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        botoes.add(cadastro);
        botoes.add(entrar);
        formulario.add(botoes, BorderLayout.SOUTH);

        JPanel tela = new JPanel(new GridBagLayout());
        tela.add(formulario, new GridBagConstraints());
        exibir(tela, entrar);
        email.requestFocusInWindow();
    }

    private void mostrarCadastro(JTextField emailLogin) {
        JTextField nome = new JTextField(20);
        JTextField email = new JTextField(emailLogin.getText(), 20);
        JPasswordField senha = new JPasswordField(20);
        JPanel cadastro = campos(new JLabel("Nome"), nome, new JLabel("E-mail"), email,
                new JLabel("Senha (mínimo de 8 caracteres)"), senha);

        while (JOptionPane.showConfirmDialog(this, cadastro, "Criar conta",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            char[] digitada = senha.getPassword();
            try {
                playerDao.cadastrar(nome.getText(), email.getText(), digitada);
                emailLogin.setText(email.getText().strip());
                JOptionPane.showMessageDialog(this, "Conta criada. Entre com seu e-mail e senha.");
                return;
            } catch (CadastroInvalidoException e) {
                mostrarErro(e.getMessage());
            } catch (DataAccessException e) {
                mostrarErroBanco(e);
                return;
            } finally {
                Arrays.fill(digitada, '\0');
                senha.setText("");
            }
        }
        senha.setText("");
    }

    private JPanel campos(Component... componentes) {
        JPanel grade = new JPanel(new GridLayout(0, 2, 8, 8));
        for (Component componente : componentes) {
            grade.add(componente);
        }
        return grade;
    }

    private void mostrarPerfil(Player perfil) {
        DefaultListModel<String> nomes = new DefaultListModel<>();
        JList<String> equipe = new JList<>(nomes);
        equipe.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JLabel qtdPokemon = new JLabel();
        JButton batalhar = new JButton("Batalhar");
        JButton remover = new JButton("Remover selecionado");
        JButton sair = new JButton("Sair da conta");
        JTextField busca = new JTextField(19);
        JButton adicionar = new JButton("Adicionar");

        Runnable atualizarEquipe = () -> {
            nomes.clear();
            for (Pokemon pokemon : perfil.getTime()) {
                nomes.addElement(pokemon.getNome() + "  ·  Nv. " + pokemon.getNivel());
            }
            qtdPokemon.setText("Seu time (" + nomes.size() + "/" + Batalha.TAMANHO_EQUIPE + ")");
            batalhar.setEnabled(nomes.size() == Batalha.TAMANHO_EQUIPE);
            remover.setEnabled(false);
        };
        atualizarEquipe.run();
        equipe.addListSelectionListener(evento -> remover.setEnabled(!equipe.isSelectionEmpty()));
        adicionar.addActionListener(evento -> executar(() -> {
            if (busca.getText().isBlank()) {
                throw new EquipeInvalidaException("Digite o nome de um Pokémon.");
            }
            playerDao.adicionarPokemon(perfil.getId(), pokemonDao.buscarAtributos(busca.getText()));
            perfil.setTime(playerDao.buscarEquipe(perfil.getId()));
            atualizarEquipe.run();
            busca.setText("");
            busca.requestFocusInWindow();
        }));
        busca.addActionListener(evento -> adicionar.doClick());
        remover.addActionListener(evento -> executar(() -> {
            int selecionado = equipe.getSelectedIndex();
            if (selecionado >= 0) {
                Pokemon pokemon = perfil.getTime().get(selecionado);
                playerDao.removerPokemon(perfil.getId(), pokemon.getId());
                perfil.setTime(playerDao.buscarEquipe(perfil.getId()));
                atualizarEquipe.run();
            }
        }));
        batalhar.addActionListener(evento -> executar(() -> iniciarBatalha(perfil.getId())));
        sair.addActionListener(evento -> mostrarLogin());

        JPanel topo = new JPanel(new BorderLayout(0, 4));
        topo.add(new JLabel("Olá, " + perfil.getNome()), BorderLayout.NORTH);
        topo.add(new JLabel("Batalhas " + perfil.getPartidas() + "   ·   Vitórias " + perfil.getVitorias()),
                BorderLayout.CENTER);
        topo.add(sair, BorderLayout.EAST);
        JPanel painelEquipe = new JPanel(new BorderLayout(0, 6));
        painelEquipe.add(qtdPokemon, BorderLayout.NORTH);
        painelEquipe.add(new JScrollPane(equipe), BorderLayout.CENTER);
        JPanel editar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        editar.add(new JLabel("Nome do Pokémon"));
        editar.add(busca);
        editar.add(adicionar);
        editar.add(remover);
        painelEquipe.add(editar, BorderLayout.SOUTH);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        acoes.add(batalhar);

        JPanel tela = new JPanel(new BorderLayout(0, 16));
        tela.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        tela.add(topo, BorderLayout.NORTH);
        tela.add(painelEquipe, BorderLayout.CENTER);
        tela.add(acoes, BorderLayout.SOUTH);
        exibir(tela, null);
    }

    private void iniciarBatalha(long idPlayer) throws EquipeInvalidaException {
        List<Pokemon> time = playerDao.buscarEquipe(idPlayer);
        List<Pokemon> adversarios = pokemonDao.sortearEquipe();
        time.forEach(factory::prepararParaBatalha);
        adversarios.forEach(factory::prepararParaBatalha);
        Batalha batalha = new Batalha(time, adversarios, movimentoDao.buscarVantagens(),
                movimentoDao.buscarStruggle());
        exibir(new TelaBatalha(batalha, playerDao, idPlayer,
                () -> executar(() -> mostrarPerfil(playerDao.buscarPlayer(idPlayer)))), null);
    }

    private void exibir(JPanel tela, JButton botaoPadrao) {
        setContentPane(tela);
        getRootPane().setDefaultButton(botaoPadrao);
        revalidate();
        repaint();
    }

    private void executar(Acao acao) {
        try {
            acao.executar();
        } catch (RegraDoJogoException e) {
            mostrarErro(e.getMessage());
        } catch (DataAccessException e) {
            mostrarErroBanco(e);
        }
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Duelo Pokémon", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarErroBanco(DataAccessException e) {
        System.err.println("Falha no MySQL: " + e.getMostSpecificCause().getMessage());
        mostrarErro("Falha no MySQL. Verifique a conexão e se os três scripts SQL foram executados.");
    }

    @FunctionalInterface
    private interface Acao {
        void executar() throws RegraDoJogoException;
    }
}
