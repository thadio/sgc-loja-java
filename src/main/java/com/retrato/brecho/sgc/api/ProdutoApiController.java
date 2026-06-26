package com.retrato.brecho.sgc.api;

import com.retrato.brecho.sgc.controlador.ControladorProduto;
import com.retrato.brecho.sgc.dominio.entidade.Produto;
import com.retrato.brecho.sgc.dto.ProdutoDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * API REST de produtos.
 *
 * Os endpoints aceitam e retornam ProdutoDTO para deixar a entidade JPA interna
 * ao sistema. Isso ajuda a manter o contrato da API estavel.
 */
@RestController
@RequestMapping("/api/produtos")
public class ProdutoApiController {

    private final ControladorProduto controladorProduto;

    public ProdutoApiController(ControladorProduto controladorProduto) {
        this.controladorProduto = controladorProduto;
    }

    /**
     * Lista produtos.
     *
     * Exemplos:
     * GET /api/produtos
     * GET /api/produtos?nome=camisa
     * GET /api/produtos?abaixoEstoqueMinimo=true
     */
    @GetMapping
    public List<ProdutoDTO> listar(@RequestParam(required = false) String nome,
                                   @RequestParam(defaultValue = "false") boolean abaixoEstoqueMinimo) {
        List<Produto> produtos;
        if (abaixoEstoqueMinimo) {
            produtos = controladorProduto.listarAbaixoDoEstoqueMinimo();
        } else if (nome != null && !nome.isBlank()) {
            produtos = controladorProduto.buscarPorNome(nome);
        } else {
            produtos = controladorProduto.listarTodos();
        }
        return produtos.stream().map(this::toDTO).toList();
    }

    /** Busca um produto pelo identificador. */
    @GetMapping("/{id}")
    public ProdutoDTO buscarPorId(@PathVariable Long id) {
        return toDTO(controladorProduto.buscarPorId(id));
    }

    /** Cria um produto. O estoque e o preco sao obrigatorios. */
    @PostMapping
    public ResponseEntity<ProdutoDTO> criar(@Valid @RequestBody ProdutoDTO dto) {
        dto.setId(null);
        Produto salvo = controladorProduto.salvar(dto);
        return ResponseEntity
                .created(URI.create("/api/produtos/" + salvo.getId()))
                .body(toDTO(salvo));
    }

    /** Atualiza um produto existente. O id da URL prevalece sobre o id do JSON. */
    @PutMapping("/{id}")
    public ProdutoDTO atualizar(@PathVariable Long id, @Valid @RequestBody ProdutoDTO dto) {
        dto.setId(id);
        return toDTO(controladorProduto.salvar(dto));
    }

    /** Remove um produto cadastrado. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        controladorProduto.excluir(id);
        return ResponseEntity.noContent().build();
    }

    private ProdutoDTO toDTO(Produto produto) {
        ProdutoDTO dto = new ProdutoDTO();
        dto.setId(produto.getId());
        dto.setNome(produto.getNome());
        dto.setDescricao(produto.getDescricao());
        dto.setPreco(produto.getPreco());
        dto.setQuantidadeEstoque(produto.getQuantidadeEstoque());
        dto.setEstoqueMinimo(produto.getEstoqueMinimo());
        dto.setCategoria(produto.getCategoria());
        dto.setTamanho(produto.getTamanho());
        return dto;
    }
}
