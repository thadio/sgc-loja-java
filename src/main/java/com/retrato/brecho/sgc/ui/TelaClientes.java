package com.retrato.brecho.sgc.ui;

import com.retrato.brecho.sgc.controlador.ControladorCliente;
import com.retrato.brecho.sgc.dominio.entidade.Cliente;
import com.retrato.brecho.sgc.dto.ClienteDTO;
import com.retrato.brecho.sgc.ui.util.UtilInterface;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Tela Swing para gestao de clientes. Permite listar, cadastrar, editar,
 * excluir e buscar clientes. Encapsula as regras:
 *  - CPF nao pode ser duplicado
 *  - Email deve ser valido
 *  - Cliente com vendas nao pode ser removido
 */
public class TelaClientes extends JInternalFrame {

    private static final long serialVersionUID = 1L;

    private final ConfigurableApplicationContext context;
    private final JTable tabela;
    private final DefaultTableModel modelo;
    private final JTextField txtId = new JTextField(8);
    private final JTextField txtNome = new JTextField(20);
    private final JTextField txtCpf = new JTextField(15);
    private final JTextField txtEmail = new JTextField(20);
    private final JTextField txtTelefone = new JTextField(15);
    private final JTextField txtEndereco = new JTextField(25);
    private final JTextField txtBusca = new JTextField(20);

    private final JButton btnNovo = new JButton("Novo");
    private final JButton btnSalvar = new JButton("Salvar");
    private final JButton btnExcluir = new JButton("Excluir");
    private final JButton btnLimpar = new JButton("Limpar");
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnListar = new JButton("Listar todos");

    public TelaClientes(ConfigurableApplicationContext context) {
        super("Gestao de Clientes", true, true, true, true);
        this.context = context;
        setSize(900, 600);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(UtilInterface.COR_FUNDO);

        modelo = new DefaultTableModel(
                new Object[]{"ID", "Nome", "CPF", "Email", "Telefone", "Endereco"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modelo);
        tabela.setRowHeight(24);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) carregarSelecionado();
        });

        add(criarPainelFormulario(), BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(criarPainelBotoes(), BorderLayout.SOUTH);

        listarTodos();
    }

    private JPanel criarPainelFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UtilInterface.COR_FUNDO);
        p.setBorder(BorderFactory.createTitledBorder("Dados do Cliente"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        txtId.setEditable(false);

        c.gridx = 0; c.gridy = 0; p.add(new JLabel("ID:"), c);
        c.gridx = 1; p.add(txtId, c);
        c.gridx = 2; p.add(new JLabel("Nome:"), c);
        c.gridx = 3; c.gridwidth = 3; p.add(txtNome, c);
        c.gridwidth = 1;

        c.gridx = 0; c.gridy = 1; p.add(new JLabel("CPF:"), c);
        c.gridx = 1; p.add(txtCpf, c);
        c.gridx = 2; p.add(new JLabel("Email:"), c);
        c.gridx = 3; c.gridwidth = 3; p.add(txtEmail, c);
        c.gridwidth = 1;

        c.gridx = 0; c.gridy = 2; p.add(new JLabel("Telefone:"), c);
        c.gridx = 1; p.add(txtTelefone, c);
        c.gridx = 2; p.add(new JLabel("Endereco:"), c);
        c.gridx = 3; c.gridwidth = 3; p.add(txtEndereco, c);
        c.gridwidth = 1;

        return p;
    }

    private JPanel criarPainelBotoes() {
        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.setBackground(UtilInterface.COR_FUNDO);
        norte.add(new JLabel("Buscar por nome:"));
        norte.add(txtBusca);
        norte.add(btnBuscar);
        norte.add(btnListar);

        JPanel sul = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sul.setBackground(UtilInterface.COR_FUNDO);
        sul.add(btnNovo);
        sul.add(btnSalvar);
        sul.add(btnExcluir);
        sul.add(btnLimpar);

        JPanel geral = new JPanel(new BorderLayout());
        geral.setBackground(UtilInterface.COR_FUNDO);
        geral.add(norte, BorderLayout.NORTH);
        geral.add(sul, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> buscarPorNome());
        btnListar.addActionListener(e -> listarTodos());
        btnNovo.addActionListener(e -> limpar());
        btnSalvar.addActionListener(e -> salvar());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limpar());

        return geral;
    }

    private void carregarSelecionado() {
        int row = tabela.getSelectedRow();
        if (row == -1) return;
        txtId.setText(modelo.getValueAt(row, 0).toString());
        txtNome.setText(modelo.getValueAt(row, 1).toString());
        txtCpf.setText(modelo.getValueAt(row, 2).toString());
        txtEmail.setText(modelo.getValueAt(row, 3).toString());
        txtTelefone.setText(modelo.getValueAt(row, 4).toString());
        txtEndereco.setText(modelo.getValueAt(row, 5).toString());
    }

    private void listarTodos() {
        try {
            ControladorCliente c = context.getBean(ControladorCliente.class);
            List<Cliente> clientes = c.listarTodos();
            modelo.setRowCount(0);
            for (Cliente cli : clientes) {
                modelo.addRow(new Object[]{
                        cli.getId(), cli.getNome(), cli.getCpf(),
                        cli.getEmail(), cli.getTelefone(), cli.getEndereco()
                });
            }
        } catch (Exception ex) {
            UtilInterface.mostrarErro(this, "Erro ao listar: " + ex.getMessage());
        }
    }

    private void buscarPorNome() {
        try {
            ControladorCliente c = context.getBean(ControladorCliente.class);
            List<Cliente> clientes = c.buscarPorNome(txtBusca.getText().trim());
            modelo.setRowCount(0);
            for (Cliente cli : clientes) {
                modelo.addRow(new Object[]{
                        cli.getId(), cli.getNome(), cli.getCpf(),
                        cli.getEmail(), cli.getTelefone(), cli.getEndereco()
                });
            }
            if (clientes.isEmpty()) {
                UtilInterface.mostrarSucesso(this, "Nenhum cliente encontrado.");
            }
        } catch (Exception ex) {
            UtilInterface.mostrarErro(this, "Erro: " + ex.getMessage());
        }
    }

    private void salvar() {
        try {
            ClienteDTO dto = new ClienteDTO();
            if (!txtId.getText().isBlank()) {
                dto.setId(Long.parseLong(txtId.getText()));
            }
            dto.setNome(txtNome.getText().trim());
            dto.setCpf(txtCpf.getText().trim());
            dto.setEmail(txtEmail.getText().trim());
            dto.setTelefone(txtTelefone.getText().trim());
            dto.setEndereco(txtEndereco.getText().trim());

            ControladorCliente c = context.getBean(ControladorCliente.class);
            c.salvar(dto);
            UtilInterface.mostrarSucesso(this, "Cliente salvo com sucesso!");
            limpar();
            listarTodos();
        } catch (Exception ex) {
            UtilInterface.mostrarErro(this, "Erro ao salvar: " + ex.getMessage());
        }
    }

    private void excluir() {
        if (txtId.getText().isBlank()) {
            UtilInterface.mostrarErro(this, "Selecione um cliente.");
            return;
        }
        if (!UtilInterface.confirmar(this, "Deseja realmente excluir este cliente?")) return;
        try {
            ControladorCliente c = context.getBean(ControladorCliente.class);
            c.excluir(Long.parseLong(txtId.getText()));
            UtilInterface.mostrarSucesso(this, "Cliente excluido.");
            limpar();
            listarTodos();
        } catch (Exception ex) {
            UtilInterface.mostrarErro(this, "Erro ao excluir: " + ex.getMessage());
        }
    }

    private void limpar() {
        txtId.setText("");
        txtNome.setText("");
        txtCpf.setText("");
        txtEmail.setText("");
        txtTelefone.setText("");
        txtEndereco.setText("");
        txtBusca.setText("");
        tabela.clearSelection();
    }
}
