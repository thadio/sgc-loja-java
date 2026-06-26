package com.retrato.brecho.sgc.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO para Item de Venda. Guarda referencia do produto e quantidade desejada.
 */
public class ItemVendaDTO {

    @NotNull(message = "Produto e obrigatorio")
    private Long produtoId;

    private String produtoNome;

    @NotNull(message = "Quantidade e obrigatoria")
    @Min(value = 1, message = "Quantidade minima e 1")
    private Integer quantidade;

    private BigDecimal precoUnitario;
    private BigDecimal subtotal;

    public ItemVendaDTO() {}

    public ItemVendaDTO(Long produtoId, String produtoNome, Integer quantidade,
                        BigDecimal precoUnitario, BigDecimal subtotal) {
        this.produtoId = produtoId;
        this.produtoNome = produtoNome;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.subtotal = subtotal;
    }

    public Long getProdutoId() { return produtoId; }
    public void setProdutoId(Long produtoId) { this.produtoId = produtoId; }

    public String getProdutoNome() { return produtoNome; }
    public void setProdutoNome(String produtoNome) { this.produtoNome = produtoNome; }

    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }

    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(BigDecimal precoUnitario) { this.precoUnitario = precoUnitario; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}
