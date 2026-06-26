package com.retrato.brecho.sgc.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * DTO de retorno para os relatorios. Permite carregar dados tanto para
 * exibicao tabular quanto para o grafico.
 */
public class RelatorioDTO {

    private String titulo;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private int totalRegistros;
    private BigDecimal valorTotalGeral = BigDecimal.ZERO;

    /** Lista detalhada de vendas. */
    private java.util.List<VendaDTO> vendas;

    /** Dados agregados por chave (produto / cliente / mes). */
    private Map<String, BigDecimal> dadosGrafico;

    public RelatorioDTO() {}

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }

    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }

    public int getTotalRegistros() { return totalRegistros; }
    public void setTotalRegistros(int totalRegistros) { this.totalRegistros = totalRegistros; }

    public BigDecimal getValorTotalGeral() { return valorTotalGeral; }
    public void setValorTotalGeral(BigDecimal valorTotalGeral) { this.valorTotalGeral = valorTotalGeral; }

    public java.util.List<VendaDTO> getVendas() { return vendas; }
    public void setVendas(java.util.List<VendaDTO> vendas) { this.vendas = vendas; }

    public Map<String, BigDecimal> getDadosGrafico() { return dadosGrafico; }
    public void setDadosGrafico(Map<String, BigDecimal> dadosGrafico) {
        this.dadosGrafico = dadosGrafico;
    }
}
