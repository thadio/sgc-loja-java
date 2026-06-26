package com.retrato.brecho.sgc.ui;

import com.retrato.brecho.sgc.controlador.ControladorUsuario;
import com.retrato.brecho.sgc.padrao.singleton.GerenciadorSessao;
import com.retrato.brecho.sgc.ui.util.UtilInterface;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.*;
import java.awt.*;

/**
 * Janela principal apos o login. Apresenta um menu lateral para
 * acessar Clientes, Produtos, Vendas e Relatorios.
 */
public class TelaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private final ConfigurableApplicationContext context;
    private final JDesktopPane desktop = new JDesktopPane();

    public TelaPrincipal(ConfigurableApplicationContext context) {
        this.context = context;
        setTitle("SGC Retrato Brecho - Painel Principal");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(UtilInterface.COR_FUNDO);
        setLayout(new BorderLayout());

        add(criarCabecalho(), BorderLayout.NORTH);
        add(criarMenuLateral(), BorderLayout.WEST);
        desktop.setBackground(new Color(245, 235, 220));
        add(desktop, BorderLayout.CENTER);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                ControladorUsuario controller = context.getBean(ControladorUsuario.class);
                controller.logout();
            }
        });
    }

    private JPanel criarCabecalho() {
        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(UtilInterface.COR_PRIMARIA);
        topo.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel titulo = new JLabel("Retrato Brecho - Sistema de Gestao Comercial");
        titulo.setFont(new Font("Serif", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);
        topo.add(titulo, BorderLayout.WEST);

        String nomeUsuario = "Visitante";
        try {
            nomeUsuario = GerenciadorSessao.getInstance().getUsuarioLogado().getUsername();
        } catch (Exception ignored) {}
        JLabel usuario = new JLabel("Ola, " + nomeUsuario);
        usuario.setFont(UtilInterface.FONTE_SUBTITULO);
        usuario.setForeground(Color.WHITE);
        topo.add(usuario, BorderLayout.EAST);

        return topo;
    }

    private JPanel criarMenuLateral() {
        JPanel menu = new JPanel();
        menu.setBackground(UtilInterface.COR_SECUNDARIA);
        menu.setLayout(new GridLayout(8, 1, 0, 8));
        menu.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));
        menu.setPreferredSize(new Dimension(220, 0));

        menu.add(criarBotaoMenu("Clientes",  e -> abrirFrame(new TelaClientes(context))));
        menu.add(criarBotaoMenu("Produtos",  e -> abrirFrame(new TelaProdutos(context))));
        menu.add(criarBotaoMenu("Vendas",    e -> abrirFrame(new TelaVendas(context))));
        menu.add(criarBotaoMenu("Relatorios", e -> abrirFrame(new TelaRelatorios(context))));

        JButton btnLogout = criarBotaoMenu("Sair", e -> {
            ControladorUsuario c = context.getBean(ControladorUsuario.class);
            c.logout();
            TelaLogin login = new TelaLogin(context);
            login.setVisible(true);
            dispose();
        });
        btnLogout.setBackground(UtilInterface.COR_PRIMARIA);
        btnLogout.setForeground(Color.WHITE);
        menu.add(btnLogout);

        return menu;
    }

    private JButton criarBotaoMenu(String texto, java.awt.event.ActionListener acao) {
        JButton b = new JButton(texto);
        b.setFont(UtilInterface.FONTE_SUBTITULO);
        b.setBackground(Color.WHITE);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UtilInterface.COR_PRIMARIA, 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        b.addActionListener(acao);
        return b;
    }

    private void abrirFrame(JInternalFrame frame) {
        // fecha qualquer janela do mesmo tipo ja aberta
        for (JInternalFrame f : desktop.getAllFrames()) {
            if (f.getClass().equals(frame.getClass())) {
                f.dispose();
            }
        }
        desktop.add(frame);
        frame.setVisible(true);
        try {
            frame.setSelected(true);
        } catch (java.beans.PropertyVetoException ignored) {}
    }
}
