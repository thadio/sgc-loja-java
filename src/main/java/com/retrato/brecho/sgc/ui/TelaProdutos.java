package com.retrato.brecho.sgc.ui;

import com.retrato.brecho.sgc.controlador.ControladorProduto;
import com.retrato.brecho.sgc.dominio.entidade.Produto;
import com.retrato.brecho.sgc.dto.ProdutoDTO;
import com.retrato.brecho.sgc.ui.util.UtilInterface;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Tela de gestao de produtos.
 * Regras aplicadas:
 *  - preco nao pode ser negativo
 *  - estoque minimo controlado (alerta visual)
 *  - bloqueio automatico na venda quando estoque insuficiente
 */
public class TelaProdutos extends JInternalFrame {

    private static final long serialVersionUID = 1L;

    private final ConfigurableApplicationContext context;
    private final DefaultTableModel modelo;
    private final JTable tabela;

    private final JTextField txtId = new JTextField(8);
    private final JTextField txtNome = new JTextField(20);
    private final JTextField txtDescricao = new JTextField(25);
    private final JTextField txtPreco = new JTextField(10);
    private final JTextField txtEstoque = new JTextField(6);
    private final JTextField txtEstoqueMin = new JTextField(6);
    private final JTextField txtCategoria = new JTextField(12);
    private final JTextField txtTamanho = new JTextField(8);
    private final JTextField txtBusca = new JTextField(15);

    private final JButton btnNovo = new JButton("Novo");
    private final JButton btnSalvar = new JButton("Salvar");
    private final JButton btnExcluir = new JButton("Excluir");
    private final JButton btnLimpar = new JButton("Limpar");
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnListar = new JButton("Listar todos");
    private final JButton btnAlertaEstoque = new JButton("Abaixo do Estoque Minimo");

    public TelaProdutos(ConfigurableApplicationContext context) {
        super("Gestao de Produtos", true, true, true, true);
        this.context = context;
        setSize(950, 600);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(UtilInterface.COR_FUNDO);

        modelo = new DefaultTableModel(
                new Object[]{"ID", "Nome", "Descricao", "Preco", "Estoque", "Est. Min", "Categoria", "Tamanho"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modelo);
        tabela.setRowHeight(24);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) carregarSelecionado();
        });

        add(criarFormulario(), BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(criarPainelBotoes(), BorderLayout.SOUTH);
        listarTodos();
    }

    private JPanel criarFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UtilInterface.COR_FUNDO);
        p.setBorder(BorderFactory.createTitledBorder("Dados do Produto"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        txtId.setEditable(false);

        c.gridx=0;c.gridy=0;p.add(new JLabel("ID:"),c); c.gridx=1;p.add(txtId,c);
        c.gridx=2;p.add(new JLabel("Nome:"),c); c.gridx=3;c.gridwidth=3;p.add(txtNome,c); c.gridwidth=1;
        c.gridx=0;c.gridy=1;p.add(new JLabel("Descricao:"),c); c.gridx=1;c.gridwidth=5;p.add(txtDescricao,c); c.gridwidth=1;
        c.gridx=0;c.gridy=2;p.add(new JLabel("Preco (R$):"),c); c.gridx=1;p.add(txtPreco,c);
        c.gridx=2;p.add(new JLabel("Estoque:"),c); c.gridx=3;p.add(txtEstoque,c);
        c.gridx=4;p.add(new JLabel("Estoque Min:"),c); c.gridx=5;p.add(txtEstoqueMin,c);
        c.gridx=0;c.gridy=3;p.add(new JLabel("Categoria:"),c); c.gridx=1;p.add(txtCategoria,c);
        c.gridx=2;p.add(new JLabel("Tamanho:"),c); c.gridx=3;p.add(txtTamanho,c);

        return p;
    }

    private JPanel criarPainelBotoes() {
        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.setBackground(UtilInterface.COR_FUNDO);
        norte.add(new JLabel("Buscar:"));
        norte.add(txtBusca);
        norte.add(btnBuscar);
        norte.add(btnListar);
        norte.add(btnAlertaEstoque);

        JPanel sul = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sul.setBackground(UtilInterface.COR_FUNDO);
        sul.add(btnNovo);
        sul.add(btnSalvar);
        sul.add(btnExcluir);
        sul.add(btnLimpar);

        JPanel geral = new JPanel(new BorderLayout());
        geral.add(norte, BorderLayout.NORTH);
        geral.add(sul, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> buscarPorNome());
        btnListar.addActionListener(e -> listarTodos());
        btnAlertaEstoque.addActionListener(e -> listarAbaixoDoMinimo());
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
        txtDescricao.setText(modelo.getValueAt(row, 2).toString());
        txtPreco.setText(modelo.getValueAt(row, 3).toString());
        txtEstoque.setText(modelo.getValueAt(row, 4).toString());
        txtEstoqueMin.setText(modelo.getValueAt(row, 5).toString());
        txtCategoria.setText(modelo.getValueAt(row, 6).toString());
        txtTamanho.setText(modelo.getValueAt(row, 7).toString());
    }

    private void listarTodos() {
        try {
            ControladorProduto c = context.getBean(ControladorProduto.class);
            preencher(c.listarTodos());
        } catch (Exception ex) {
            UtilInterface.mostrarErro(this, "Erro: " + ex.getMessage());
        }
    }

    private void buscarPorNome() {
        try {
            ControladorProduto c = context.getBean(ControladorProduto.class);
            preencher(c.buscarPorNome(txtBusca.getText().trim()));
        } catch (Exception ex) {
            UtilInterface.mostrarErro(this, "Erro: " + ex.getMessage());
        }
    }

    private void listarAbaixoDoMinimo() {
        try {
            ControladorProduto c = context.getBean(ControladorProduto.class);
            List<Produto> prods = c.listarAbaixoDoEstoqueMinimo();
            preencher(prods);
            if (!prods.isEmpty()) {
                UtilInterface.mostrarSucesso(this, prods.size() + " produto(s) abaixo do estoque minimo.");
            }
        } catch (Exception ex) {
            UtilInterface.mostrarErro(this, "Erro: " + ex.getMessage());
        }
    }

    private void preencher(List<Produto> produtos) {
        modelo.setRowCount(0);
        for (Produto p : produtos) {
            modelo.addRow(new Object[]{
                    p.getId(), p.getNome(), p.getDescricao(),
                    UtilInterface.formatarMoeda(p.getPreco()),
                    p.getQuantidadeEstoque(), p.getEstoqueMinimo(),
                    p.getCategoria(), p.getTamanho()
            });
        }
    }

    private void salvar() {
        try {
            ProdutoDTO dto = new ProdutoDTO();
            if (!txtId.getText().isBlank()) dto.setId(Long.parseLong(txtId.getText()));
            dto.setNome(txtNome.getText().trim());
            dto.setDescricao(txtDescricao.getText().trim());
            dto.setPreco(new BigDecimal(txtPreco.getText().replace(",", ".")));
            dto.setQuantidadeEstoque(Integer.parseInt(txtEstoque.getText()));
            dto.setEstoqueMinimo(Integer.parseInt(txtEstoqueMin.getText()));
            dto.setCategoria(txtCategoria.getText().trim());
            dto.setTamanho(txtTamanho.getText().trim());

            ControladorProduto c = context.getBean(ControladorProduto.class);
            c.salvar(dto);
            UtilInterface.mostrarSucesso(this, "Produto salvo com sucesso!");
            limpar();
            listarTodos();
        } catch (NumberFormatException nfe) {
            UtilInterface.mostrarErro(this, "Verifique os campos numericos (preco, estoque).");
        } catch (Exception ex) {
            UtilInterface.mostrarErro(this, "Erro ao salvar: " + ex.getMessage());
        }
    }

    private void excluir() {
        if (txtId.getText().isBlank()) {
            UtilInterface.mostrarErro(this, "Selecione um produto.");
            return;
        }
        if (!UtilInterface.confirmar(this, "Excluir este produto?")) return;
        try {
            ControladorProduto c = context.getBean(ControladorProduto.class);
            c.excluir(Long.parseLong(txtId.getText()));
            UtilInterface.mostrarSucesso(this, "Produto excluido.");
            limpar();
            listarTodos();
        } catch (Exception ex) {
            UtilInterface.mostrarErro(this, "Erro ao excluir: " + ex.getMessage());
        }
    }

    private void limpar() {
        txtId.setText("");
        txtNome.setText("");
        txtDescricao.setText("");
        txtPreco.setText("");
        txtEstoque.setText("");
        txtEstoqueMin.setText("5");
        txtCategoria.setText("");
        txtTamanho.setText("");
        txtBusca.setText("");
        tabela.clearSelection();
    }
}
