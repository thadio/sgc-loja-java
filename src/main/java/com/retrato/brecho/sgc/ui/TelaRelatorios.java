package com.retrato.brecho.sgc.ui;

import com.retrato.brecho.sgc.controlador.ControladorRelatorio;
import com.retrato.brecho.sgc.dto.RelatorioDTO;
import com.retrato.brecho.sgc.padrao.fabrica.FabricaRelatorio.TipoRelatorio;
import com.retrato.brecho.sgc.ui.util.UtilInterface;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * Tela de relatorios. Permite escolher o tipo (Factory) e o periodo,
 * gerando tabelas e graficos de barras.
 *
 * Tipos disponiveis:
 *  - Por Produto
 *  - Por Cliente
 *  - Por Periodo
 *  - Vendas Anuais (grafico de representacao anual)
 */
public class TelaRelatorios extends JInternalFrame {

    private static final long serialVersionUID = 1L;

    private final ConfigurableApplicationContext context;
    private final JComboBox<TipoRelatorio> comboTipo;
    private final JTextField txtDataInicio = new JTextField(10);
    private final JTextField txtDataFim = new JTextField(10);
    private final JTextArea txtResumo = new JTextArea();
    private final JPanel painelGrafico = new JPanel(new BorderLayout());

    private final JButton btnGerar = new JButton("Gerar Relatorio");

    public TelaRelatorios(ConfigurableApplicationContext context) {
        super("Relatorios de Vendas", true, true, true, true);
        this.context = context;
        setSize(900, 650);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(UtilInterface.COR_FUNDO);

        comboTipo = new JComboBox<>(new TipoRelatorio[]{
                TipoRelatorio.POR_PRODUTO,
                TipoRelatorio.POR_CLIENTE,
                TipoRelatorio.POR_PERIODO,
                TipoRelatorio.VENDAS_ANUAIS
        });

        // preenche com o mes corrente
        LocalDate hoje = LocalDate.now();
        txtDataInicio.setText(hoje.withDayOfMonth(1).toString());
        txtDataFim.setText(hoje.toString());

        add(criarPainelFiltros(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(txtResumo), painelGrafico);
        split.setDividerLocation(360);
        add(split, BorderLayout.CENTER);

        painelGrafico.setBackground(Color.WHITE);
        txtResumo.setEditable(false);
        txtResumo.setFont(new Font("Monospaced", Font.PLAIN, 13));
    }

    private JPanel criarPainelFiltros() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        p.setBackground(UtilInterface.COR_FUNDO);
        p.setBorder(BorderFactory.createTitledBorder("Filtros"));
        p.add(new JLabel("Tipo:"));
        p.add(comboTipo);
        p.add(new JLabel("De (AAAA-MM-DD):"));
        p.add(txtDataInicio);
        p.add(new JLabel("Ate:"));
        p.add(txtDataFim);
        btnGerar.setBackground(UtilInterface.COR_PRIMARIA);
        btnGerar.setForeground(UtilInterface.COR_TEXTO);
        p.add(btnGerar);
        btnGerar.addActionListener(e -> gerar());
        return p;
    }

    private void gerar() {
        try {
            TipoRelatorio tipo = (TipoRelatorio) comboTipo.getSelectedItem();
            LocalDate inicio = LocalDate.parse(txtDataInicio.getText());
            LocalDate fim = LocalDate.parse(txtDataFim.getText());

            ControladorRelatorio c = context.getBean(ControladorRelatorio.class);
            RelatorioDTO rel = c.gerar(tipo, inicio, fim, null);

            // ====== Resumo textual ======
            StringBuilder sb = new StringBuilder();
            sb.append(rel.getTitulo()).append("\n");
            sb.append("Periodo: ").append(rel.getDataInicio())
                    .append(" ate ").append(rel.getDataFim()).append("\n\n");
            sb.append("Registros: ").append(rel.getTotalRegistros()).append("\n");
            sb.append("Total geral: ").append(UtilInterface.formatarMoeda(rel.getValorTotalGeral())).append("\n\n");
            sb.append(String.format("%-35s %15s%n", "Chave", "Valor"));
            sb.append("-".repeat(55)).append("\n");
            if (rel.getDadosGrafico() != null) {
                for (Map.Entry<String, BigDecimal> e : rel.getDadosGrafico().entrySet()) {
                    sb.append(String.format("%-35s %15s%n",
                            truncar(e.getKey(), 35),
                            UtilInterface.formatarMoeda(e.getValue())));
                }
            }
            txtResumo.setText(sb.toString());

            // ====== Grafico ======
            painelGrafico.removeAll();
            painelGrafico.add(criarGrafico(tipo, rel), BorderLayout.CENTER);
            painelGrafico.revalidate();
            painelGrafico.repaint();

        } catch (Exception ex) {
            UtilInterface.mostrarErro(this, "Erro ao gerar relatorio: " + ex.getMessage());
        }
    }

    private ChartPanel criarGrafico(TipoRelatorio tipo, RelatorioDTO rel) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        if (rel.getDadosGrafico() != null) {
            for (Map.Entry<String, BigDecimal> e : rel.getDadosGrafico().entrySet()) {
                dataset.addValue(e.getValue(), "Vendas (R$)", e.getKey());
            }
        }

        String titulo = rel.getTitulo();
        JFreeChart chart;
        if (tipo == TipoRelatorio.VENDAS_ANUAIS) {
            chart = ChartFactory.createLineChart(
                    titulo, "Ano", "Total Vendido (R$)",
                    dataset);
        } else {
            chart = ChartFactory.createBarChart(
                    titulo, "Chave", "Total (R$)",
                    dataset);
        }
        chart.getTitle().setFont(UtilInterface.FONTE_TITULO);
        return new ChartPanel(chart);
    }

    private String truncar(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 3) + "..." : s;
    }
}
