package com.retrato.brecho.sgc.ui;

import com.retrato.brecho.sgc.controlador.ControladorCliente;
import com.retrato.brecho.sgc.controlador.ControladorProduto;
import com.retrato.brecho.sgc.controlador.ControladorVenda;
import com.retrato.brecho.sgc.dominio.entidade.Cliente;
import com.retrato.brecho.sgc.dominio.entidade.Produto;
import com.retrato.brecho.sgc.dto.ItemVendaDTO;
import com.retrato.brecho.sgc.dto.VendaDTO;
import com.retrato.brecho.sgc.padrao.singleton.GerenciadorSessao;
import com.retrato.brecho.sgc.ui.util.UtilInterface;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Tela de registro de vendas. Inclui:
 *  - Selecao do cliente
 *  - Adicao de varios itens (produto + quantidade)
 *  - Calculo automatico do valor total
 *  - Atualizacao do estoque apos confirmar
 *  - Bloqueio se estoque insuficiente
 */
public class TelaVendas extends JInternalFrame {

    private static final long serialVersionUID = 1L;

    private final ConfigurableApplicationContext context;

    private final JComboBox<ItemSelecionavel<Cliente>> comboClientes = new JComboBox<>();
    private final JComboBox<ItemSelecionavel<Produto>> comboProdutos = new JComboBox<>();
    private final JSpinner spinnerQuantidade = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final DefaultTableModel modeloItens;
    private final JTable tabelaItens;
    private final JLabel lblTotal = new JLabel("R$ 0,00");
    private final List<ItemVendaDTO> itensVenda = new ArrayList<>();

    private final JButton btnAdicionarItem = new JButton("Adicionar Item");
    private final JButton btnRemoverItem = new JButton("Remover Item");
    private final JButton btnFinalizar = new JButton("Finalizar Venda");
    private final JButton btnLimpar = new JButton("Limpar");

    public TelaVendas(ConfigurableApplicationContext context) {
        super("Registro de Vendas", true, true, true, true);
        this.context = context;
        setSize(900, 600);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(UtilInterface.COR_FUNDO);

        modeloItens = new DefaultTableModel(
                new Object[]{"Produto", "Qtd", "Preco Un.", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelaItens = new JTable(modeloItens);
        tabelaItens.setRowHeight(22);

        add(criarTopo(), BorderLayout.NORTH);
        add(new JScrollPane(tabelaItens), BorderLayout.CENTER);
        add(criarRodape(), BorderLayout.SOUTH);

        carregarClientes();
        carregarProdutos();
    }

    private JPanel criarTopo() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UtilInterface.COR_FUNDO);
        p.setBorder(BorderFactory.createTitledBorder("Nova Venda"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0;
        p.add(new JLabel("Cliente:"), c);
        c.gridx = 1; c.gridwidth = 3;
        p.add(comboClientes, c);
        c.gridwidth = 1;

        c.gridx = 0; c.gridy = 1;
        p.add(new JLabel("Produto:"), c);
        c.gridx = 1;
        p.add(comboProdutos, c);
        c.gridx = 2;
        p.add(new JLabel("Qtd:"), c);
        c.gridx = 3;
        p.add(spinnerQuantidade, c);
        c.gridx = 4;
        p.add(btnAdicionarItem, c);
        c.gridx = 5;
        p.add(btnRemoverItem, c);

        comboClientes.setPreferredSize(new Dimension(300, 26));
        comboProdutos.setPreferredSize(new Dimension(300, 26));
        btnAdicionarItem.addActionListener(e -> adicionarItem());
        btnRemoverItem.addActionListener(e -> removerItem());

        return p;
    }

    private JPanel criarRodape() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UtilInterface.COR_FUNDO);
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTotal.setForeground(UtilInterface.COR_PRIMARIA);
        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        esquerda.setBackground(UtilInterface.COR_FUNDO);
        esquerda.add(new JLabel("Valor total: "));
        esquerda.add(lblTotal);

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        direita.setBackground(UtilInterface.COR_FUNDO);
        btnFinalizar.setBackground(UtilInterface.COR_PRIMARIA);
        btnFinalizar.setForeground(Color.WHITE);
        btnFinalizar.setFont(UtilInterface.FONTE_SUBTITULO);
        btnLimpar.setFont(UtilInterface.FONTE_SUBTITULO);
        direita.add(btnFinalizar);
        direita.add(btnLimpar);

        btnFinalizar.addActionListener(e -> finalizarVenda());
        btnLimpar.addActionListener(e -> limpar());

        p.add(esquerda, BorderLayout.WEST);
        p.add(direita, BorderLayout.EAST);
        return p;
    }

    private void carregarClientes() {
        try {
            comboClientes.removeAllItems();
            ControladorCliente c = context.getBean(ControladorCliente.class);
            for (Cliente cli : c.listarTodos()) {
                comboClientes.addItem(new ItemSelecionavel<>(cli, cli.getNome() + " - " + cli.getCpf()));
            }
        } catch (Exception ex) {
            UtilInterface.mostrarErro(this, "Erro ao carregar clientes: " + ex.getMessage());
        }
    }

    private void carregarProdutos() {
        try {
            comboProdutos.removeAllItems();
            ControladorProduto c = context.getBean(ControladorProduto.class);
            for (Produto p : c.listarTodos()) {
                comboProdutos.addItem(new ItemSelecionavel<>(p,
                        p.getNome() + " | " + UtilInterface.formatarMoeda(p.getPreco())
                                + " | estoque: " + p.getQuantidadeEstoque()));
            }
        } catch (Exception ex) {
            UtilInterface.mostrarErro(this, "Erro ao carregar produtos: " + ex.getMessage());
        }
    }

    private void adicionarItem() {
        ItemSelecionavel<Produto> wrap = getProdutoSelecionado();
        if (wrap == null) {
            UtilInterface.mostrarErro(this, "Cadastre produtos antes de registrar uma venda.");
            return;
        }
        Produto produto = wrap.valor;
        int qtd = (Integer) spinnerQuantidade.getValue();

        if (!produto.temEstoqueSuficiente(qtd)) {
            UtilInterface.mostrarErro(this,
                    "Estoque insuficiente para " + produto.getNome()
                    + " (disponivel: " + produto.getQuantidadeEstoque() + ").");
            return;
        }

        // Se ja existir o mesmo produto na lista, soma a quantidade
        for (ItemVendaDTO it : itensVenda) {
            if (it.getProdutoId().equals(produto.getId())) {
                int novaQtd = it.getQuantidade() + qtd;
                if (!produto.temEstoqueSuficiente(novaQtd)) {
                    UtilInterface.mostrarErro(this, "Quantidade total excede o estoque disponivel.");
                    return;
                }
                it.setQuantidade(novaQtd);
                it.setSubtotal(it.getPrecoUnitario().multiply(BigDecimal.valueOf(novaQtd)));
                atualizarTabelaItens();
                return;
            }
        }

        BigDecimal preco = produto.getPreco();
        BigDecimal subtotal = preco.multiply(BigDecimal.valueOf(qtd));
        ItemVendaDTO item = new ItemVendaDTO(produto.getId(), produto.getNome(),
                qtd, preco, subtotal);
        itensVenda.add(item);
        atualizarTabelaItens();
    }

    private void removerItem() {
        int row = tabelaItens.getSelectedRow();
        if (row == -1) return;
        itensVenda.remove(row);
        atualizarTabelaItens();
    }

    private void atualizarTabelaItens() {
        modeloItens.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (ItemVendaDTO it : itensVenda) {
            modeloItens.addRow(new Object[]{
                    it.getProdutoNome(), it.getQuantidade(),
                    UtilInterface.formatarMoeda(it.getPrecoUnitario()),
                    UtilInterface.formatarMoeda(it.getSubtotal())
            });
            total = total.add(it.getSubtotal());
        }
        lblTotal.setText(UtilInterface.formatarMoeda(total));
    }

    private void finalizarVenda() {
        ItemSelecionavel<Cliente> wrap = getClienteSelecionado();
        if (wrap == null) {
            UtilInterface.mostrarErro(this, "Selecione um cliente.");
            return;
        }
        if (itensVenda.isEmpty()) {
            UtilInterface.mostrarErro(this, "Adicione ao menos um item a venda.");
            return;
        }
        try {
            VendaDTO dto = new VendaDTO();
            dto.setClienteId(wrap.valor.getId());
            dto.setUsuarioId(GerenciadorSessao.getInstance().getUsuarioLogado().getId());
            dto.setItens(new ArrayList<>(itensVenda));

            ControladorVenda c = context.getBean(ControladorVenda.class);
            c.registrar(dto);

            UtilInterface.mostrarSucesso(this,
                    "Venda registrada com sucesso! Valor total: " + UtilInterface.formatarMoeda(dto.getValorTotal()));
            limpar();
            carregarProdutos(); // recarrega estoque
        } catch (Exception ex) {
            UtilInterface.mostrarErro(this, "Erro ao registrar venda: " + ex.getMessage());
        }
    }

    private void limpar() {
        itensVenda.clear();
        atualizarTabelaItens();
        spinnerQuantidade.setValue(1);
        if (comboClientes.getItemCount() > 0) comboClientes.setSelectedIndex(0);
        if (comboProdutos.getItemCount() > 0) comboProdutos.setSelectedIndex(0);
    }

    private ItemSelecionavel<Cliente> getClienteSelecionado() {
        int index = comboClientes.getSelectedIndex();
        return index >= 0 ? comboClientes.getItemAt(index) : null;
    }

    private ItemSelecionavel<Produto> getProdutoSelecionado() {
        int index = comboProdutos.getSelectedIndex();
        return index >= 0 ? comboProdutos.getItemAt(index) : null;
    }

    /** Wrapper para o JComboBox exibir um rotulo amigavel mantendo o objeto original. */
    private static class ItemSelecionavel<T> {
        final T valor;
        final String rotulo;
        ItemSelecionavel(T valor, String rotulo) {
            this.valor = valor;
            this.rotulo = rotulo;
        }
        @Override public String toString() { return rotulo; }
    }
}
