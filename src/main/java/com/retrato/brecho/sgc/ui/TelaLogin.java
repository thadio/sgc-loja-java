package com.retrato.brecho.sgc.ui;

import com.retrato.brecho.sgc.controlador.ControladorUsuario;
import com.retrato.brecho.sgc.dto.LoginDTO;
import com.retrato.brecho.sgc.ui.util.UtilInterface;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.*;
import java.awt.*;

/**
 * Tela de login do sistema. Primeira tela exibida pela aplicacao.
 * Apos autenticacao, instancia o TelaPrincipal com o contexto do Spring.
 */
public class TelaLogin extends JFrame {

    private static final long serialVersionUID = 1L;

    private final ConfigurableApplicationContext context;
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtSenha = new JPasswordField(20);
    private final JButton btnEntrar = new JButton("Entrar");
    private final JButton btnSair = new JButton("Sair");

    public TelaLogin(ConfigurableApplicationContext context) {
        this.context = context;
        UtilInterface.configurarLookAndFeel();
        inicializar();
    }

    private void inicializar() {
        setTitle("SGC Retrato Brecho - Login");
        setSize(480, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ====== Cabecalho ======
        JPanel topo = new JPanel();
        topo.setBackground(UtilInterface.COR_PRIMARIA);
        topo.setLayout(new BorderLayout());
        topo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel("Retrato Brecho", SwingConstants.CENTER);
        titulo.setFont(new Font("Serif", Font.BOLD, 28));
        titulo.setForeground(Color.WHITE);
        JLabel subtitulo = new JLabel("Sistema de Gestao Comercial", SwingConstants.CENTER);
        subtitulo.setFont(UtilInterface.FONTE_SUBTITULO);
        subtitulo.setForeground(Color.WHITE);
        topo.add(titulo, BorderLayout.CENTER);
        topo.add(subtitulo, BorderLayout.SOUTH);
        add(topo, BorderLayout.NORTH);

        // ====== Formulario ======
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UtilInterface.COR_FUNDO);
        form.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(8, 8, 8, 8);

        JLabel lblUser = new JLabel("Usuario:");
        lblUser.setFont(UtilInterface.FONTE_SUBTITULO);
        c.gridx = 0; c.gridy = 0;
        form.add(lblUser, c);
        c.gridx = 1;
        form.add(txtUsername, c);

        JLabel lblSenha = new JLabel("Senha:");
        lblSenha.setFont(UtilInterface.FONTE_SUBTITULO);
        c.gridx = 0; c.gridy = 1;
        form.add(lblSenha, c);
        c.gridx = 1;
        form.add(txtSenha, c);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        botoes.setBackground(UtilInterface.COR_FUNDO);
        btnEntrar.setBackground(UtilInterface.COR_PRIMARIA);
        btnEntrar.setForeground(Color.WHITE);
        btnEntrar.setFont(UtilInterface.FONTE_SUBTITULO);
        btnEntrar.setFocusPainted(false);
        btnSair.setBackground(UtilInterface.COR_SECUNDARIA);
        btnSair.setFont(UtilInterface.FONTE_SUBTITULO);
        botoes.add(btnEntrar);
        botoes.add(btnSair);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        form.add(botoes, c);

        add(form, BorderLayout.CENTER);

        // ====== Rodape com dicas ======
        JLabel rodape = new JLabel("Usuarios de teste: admin/admin123  |  vendedor/venda123",
                SwingConstants.CENTER);
        rodape.setFont(UtilInterface.FONTE_NORMAL);
        rodape.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(rodape, BorderLayout.SOUTH);

        // ====== Eventos ======
        btnEntrar.addActionListener(e -> autenticar());
        btnSair.addActionListener(e -> System.exit(0));
        getRootPane().setDefaultButton(btnEntrar);
    }

    private void autenticar() {
        String username = txtUsername.getText().trim();
        String senha = new String(txtSenha.getPassword());

        if (username.isEmpty() || senha.isEmpty()) {
            UtilInterface.mostrarErro(this, "Informe usuario e senha.");
            return;
        }

        try {
            ControladorUsuario controller = context.getBean(ControladorUsuario.class);
            controller.autenticar(new LoginDTO(username, senha));

            UtilInterface.mostrarSucesso(this, "Login realizado com sucesso!");
            TelaPrincipal main = new TelaPrincipal(context);
            main.setVisible(true);
            dispose();
        } catch (Exception ex) {
            UtilInterface.mostrarErro(this, "Falha no login: " + ex.getMessage());
            txtSenha.setText("");
        }
    }
}
