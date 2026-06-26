package com.retrato.brecho.sgc.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * DTO para Produto. Mantem a camada Swing/web isolada da entidade.
 */
public class ProdutoDTO {

    private Long id;

    @NotBlank(message = "Nome e obrigatorio")
    @Size(min = 2, max = 150)
    private String nome;

    @Size(max = 500)
    private String descricao;

    @NotNull(message = "Preco e obrigatorio")
    @DecimalMin(value = "0.00", message = "Preco nao pode ser negativo")
    private BigDecimal preco;

    @NotNull(message = "Quantidade em estoque e obrigatoria")
    @Min(value = 0, message = "Estoque nao pode ser negativo")
    private Integer quantidadeEstoque;

    @Min(value = 0, message = "Estoque minimo nao pode ser negativo")
    private Integer estoqueMinimo = 5;

    private String categoria;
    private String tamanho;

    public ProdutoDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public BigDecimal getPreco() { return preco; }
    public void setPreco(BigDecimal preco) { this.preco = preco; }

    public Integer getQuantidadeEstoque() { return quantidadeEstoque; }
    public void setQuantidadeEstoque(Integer quantidadeEstoque) { this.quantidadeEstoque = quantidadeEstoque; }

    public Integer getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(Integer estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getTamanho() { return tamanho; }
    public void setTamanho(String tamanho) { this.tamanho = tamanho; }
}
