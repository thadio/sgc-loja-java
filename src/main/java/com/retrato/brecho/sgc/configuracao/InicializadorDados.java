package com.retrato.brecho.sgc.configuracao;

import com.retrato.brecho.sgc.aplicacao.ServicoUsuario;
import com.retrato.brecho.sgc.dominio.entidade.Perfil;
import com.retrato.brecho.sgc.dominio.entidade.Produto;
import com.retrato.brecho.sgc.dominio.entidade.Usuario;
import com.retrato.brecho.sgc.dto.ClienteDTO;
import com.retrato.brecho.sgc.dto.ProdutoDTO;
import com.retrato.brecho.sgc.aplicacao.ServicoCliente;
import com.retrato.brecho.sgc.aplicacao.ServicoProduto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Popula o banco com dados de demonstracao na primeira execucao.
 * Garante que o usuario tenha algo para testar logo de inicio.
 */
@Component
public class InicializadorDados implements CommandLineRunner {

    @Autowired
    private ServicoUsuario usuarioService;

    @Autowired
    private ServicoCliente clienteService;

    @Autowired
    private ServicoProduto produtoService;

    @Override
    public void run(String... args) {
        // usuario admin padrao
        if (usuarioService.listarTodos().isEmpty()) {
            usuarioService.cadastrar("admin", "admin123", Perfil.ADMIN);
            usuarioService.cadastrar("vendedor", "venda123", Perfil.VENDEDOR);
        }

        // produtos de exemplo (roupas de brecho)
        if (produtoService.listarTodos().isEmpty()) {
            cadastrarProduto("Camisa Floral Anos 80", "Camisa vintage em otimo estado", new BigDecimal("49.90"), 12, 3, "Camisa", "M");
            cadastrarProduto("Calca Jeans Wide Leg", "Calca jeans desbotada estilo retrô", new BigDecimal("89.90"), 8, 2, "Calca", "G");
            cadastrarProduto("Vestido Boho", "Vestido longo estilo boho", new BigDecimal("119.90"), 5, 2, "Vestido", "P");
            cadastrarProduto("Jaqueta de Couro", "Jaqueta de couro sintetico vintage", new BigDecimal("149.90"), 3, 1, "Jaqueta", "M");
            cadastrarProduto("Saia Midi", "Saia midi floral", new BigDecimal("69.90"), 10, 3, "Saia", "M");
            cadastrarProduto("Blusa de La", "Blusa de la tricotada", new BigDecimal("59.90"), 6, 2, "Blusa", "G");
        }

        // clientes de exemplo
        if (clienteService.listarTodos().isEmpty()) {
            cadastrarCliente("Maria Silva", "123.456.789-00", "maria@email.com", "(11) 98765-4321", "Rua das Flores, 100 - SP");
            cadastrarCliente("Joao Santos", "987.654.321-00", "joao@email.com", "(21) 91234-5678", "Av. Brasil, 200 - RJ");
            cadastrarCliente("Ana Pereira", "456.789.123-00", "ana@email.com", "(31) 99876-5432", "Rua A, 300 - MG");
        }
    }

    private void cadastrarProduto(String nome, String descricao, BigDecimal preco,
                                  int qtd, int minimo, String categoria, String tamanho) {
        ProdutoDTO dto = new ProdutoDTO();
        dto.setNome(nome);
        dto.setDescricao(descricao);
        dto.setPreco(preco);
        dto.setQuantidadeEstoque(qtd);
        dto.setEstoqueMinimo(minimo);
        dto.setCategoria(categoria);
        dto.setTamanho(tamanho);
        produtoService.salvar(dto);
    }

    private void cadastrarCliente(String nome, String cpf, String email, String telefone, String endereco) {
        ClienteDTO dto = new ClienteDTO();
        dto.setNome(nome);
        dto.setCpf(cpf);
        dto.setEmail(email);
        dto.setTelefone(telefone);
        dto.setEndereco(endereco);
        clienteService.salvar(dto);
    }
}
