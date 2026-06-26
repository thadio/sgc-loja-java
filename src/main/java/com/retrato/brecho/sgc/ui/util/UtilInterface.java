package com.retrato.brecho.sgc.ui.util;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * Utilitarios visuais compartilhados pelas telas Swing.
 * Centraliza formatadores, cores e estilos do SGC.
 */
public final class UtilInterface {

    private UtilInterface() {}

    // ====== Cores e fontes do tema Retrato Brecho ======
    public static final Color COR_PRIMARIA   = new Color(178, 34, 52);    // vermelho retrato
    public static final Color COR_SECUNDARIA = new Color(245, 222, 179);  // bege
    public static final Color COR_FUNDO      = new Color(252, 248, 240);  // off-white
    public static final Color COR_TEXTO      = new Color(40, 40, 40);

    public static final Font FONTE_TITULO    = new Font("Serif", Font.BOLD, 22);
    public static final Font FONTE_SUBTITULO = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONTE_NORMAL    = new Font("SansSerif", Font.PLAIN, 13);

    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(
            new Locale("pt", "BR"));
    private static final SimpleDateFormat DATA = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    public static String formatarMoeda(BigDecimal valor) {
        return valor == null ? "-" : MOEDA.format(valor);
    }

    public static String formatarData(java.time.LocalDateTime data) {
        return data == null ? "-" : DATA.format(
                java.sql.Timestamp.valueOf(data));
    }

    public static String formatarData(java.time.LocalDate data) {
        return data == null ? "-" : data.toString();
    }

    /** Exibe um dialog de erro padronizado. */
    public static void mostrarErro(Component parent, String mensagem) {
        JOptionPane.showMessageDialog(parent, mensagem, "Erro",
                JOptionPane.ERROR_MESSAGE);
    }

    /** Exibe um dialog de sucesso padronizado. */
    public static void mostrarSucesso(Component parent, String mensagem) {
        JOptionPane.showMessageDialog(parent, mensagem, "Sucesso",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /** Pergunta de confirmacao (sim/nao). */
    public static boolean confirmar(Component parent, String mensagem) {
        int r = JOptionPane.showConfirmDialog(parent, mensagem, "Confirmacao",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return r == JOptionPane.YES_OPTION;
    }

    /** Cria um JTable com modelo nao editavel. */
    public static JTable criarTabelaNaoEditavel(Object[] colunas, int linhas) {
        DefaultTableModel model = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tabela = new JTable(model);
        tabela.setFont(FONTE_NORMAL);
        tabela.setRowHeight(24);
        tabela.getTableHeader().setFont(FONTE_SUBTITULO);
        tabela.getTableHeader().setBackground(COR_PRIMARIA);
        tabela.getTableHeader().setForeground(Color.WHITE);
        tabela.setSelectionBackground(COR_SECUNDARIA);
        tabela.setGridColor(new Color(220, 220, 220));
        return tabela;
    }

    /** Configura aparencia global dos JOptionPane e componentes. */
    public static void configurarLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("OptionPane.background", COR_FUNDO);
            UIManager.put("Panel.background", COR_FUNDO);
        } catch (Exception ignored) {}
    }
}
