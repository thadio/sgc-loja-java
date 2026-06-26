package com.retrato.brecho.sgc.aplicacao;

import com.retrato.brecho.sgc.dominio.entidade.Produto;
import com.retrato.brecho.sgc.dominio.excecao.ExcecaoNegocio;
import com.retrato.brecho.sgc.dominio.excecao.RecursoNaoEncontrado;
import com.retrato.brecho.sgc.dto.ProdutoDTO;
import com.retrato.brecho.sgc.repositorio.RepositorioProduto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ServicoProduto {

    @Autowired
    private RepositorioProduto produtoRepository;

    @Transactional(readOnly = true)
    public List<Produto> listarTodos() {
        return produtoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Produto> buscarPorNome(String nome) {
        return produtoRepository.findByNomeContainingIgnoreCase(nome);
    }

    @Transactional(readOnly = true)
    public Produto buscarPorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontrado("Produto nao encontrado: id=" + id));
    }

    @Transactional(readOnly = true)
    public List<Produto> listarAbaixoDoEstoqueMinimo() {
        return produtoRepository.listarProdutosAbaixoDoEstoqueMinimo();
    }

    @Transactional
    public Produto salvar(ProdutoDTO dto) {
        validar(dto);
        Produto produto = new Produto();
        copiarParaEntidade(dto, produto);
        return produtoRepository.save(produto);
    }

    @Transactional
    public void excluir(Long id) {
        Produto produto = buscarPorId(id);
        produtoRepository.delete(produto);
    }

    /** Reduz estoque apos uma venda. */
    @Transactional
    public Produto debitarEstoque(Long id, int quantidade) {
        Produto produto = buscarPorId(id);
        if (!produto.temEstoqueSuficiente(quantidade)) {
            throw new ExcecaoNegocio(
                    "Estoque insuficiente para o produto " + produto.getNome()
                    + " (disponivel: " + produto.getQuantidadeEstoque() + ").");
        }
        produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() - quantidade);
        return produtoRepository.save(produto);
    }

    private void validar(ProdutoDTO dto) {
        if (dto.getNome() == null || dto.getNome().isBlank()) {
            throw new ExcecaoNegocio("Nome do produto e obrigatorio");
        }
        if (dto.getPreco() == null || dto.getPreco().compareTo(BigDecimal.ZERO) < 0) {
            throw new ExcecaoNegocio("Preco nao pode ser negativo");
        }
        if (dto.getQuantidadeEstoque() == null || dto.getQuantidadeEstoque() < 0) {
            throw new ExcecaoNegocio("Quantidade em estoque invalida");
        }
    }

    private void copiarParaEntidade(ProdutoDTO dto, Produto produto) {
        produto.setId(dto.getId());
        produto.setNome(dto.getNome());
        produto.setDescricao(dto.getDescricao());
        produto.setPreco(dto.getPreco());
        produto.setQuantidadeEstoque(dto.getQuantidadeEstoque());
        produto.setEstoqueMinimo(dto.getEstoqueMinimo() != null ? dto.getEstoqueMinimo() : 5);
        produto.setCategoria(dto.getCategoria());
        produto.setTamanho(dto.getTamanho());
    }
}
