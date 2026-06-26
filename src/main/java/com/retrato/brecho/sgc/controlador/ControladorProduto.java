package com.retrato.brecho.sgc.controlador;

import com.retrato.brecho.sgc.aplicacao.ServicoProduto;
import com.retrato.brecho.sgc.dominio.entidade.Produto;
import com.retrato.brecho.sgc.dto.ProdutoDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ControladorProduto {

    @Autowired
    private ServicoProduto produtoService;

    public List<Produto> listarTodos() {
        return produtoService.listarTodos();
    }

    public List<Produto> buscarPorNome(String nome) {
        return produtoService.buscarPorNome(nome);
    }

    public Produto buscarPorId(Long id) {
        return produtoService.buscarPorId(id);
    }

    public List<Produto> listarAbaixoDoEstoqueMinimo() {
        return produtoService.listarAbaixoDoEstoqueMinimo();
    }

    public Produto salvar(ProdutoDTO dto) {
        return produtoService.salvar(dto);
    }

    public void excluir(Long id) {
        produtoService.excluir(id);
    }
}
