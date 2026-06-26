# Diagrama de Classes - SGC Retrato Brecho

> O diagrama abaixo foi gerado em Mermaid e cobre as principais
> classes do dominio, camadas de servico, controllers e UI.

```mermaid
classDiagram
    direction LR

    class Usuario {
        -Long id
        -String username
        -String senha
        -Perfil perfil
        -LocalDateTime dataCriacao
        -LocalDateTime ultimoAcesso
        -String tokenSessao
        -LocalDateTime tokenExpiracao
    }

    class Perfil {
        <<enumeration>>
        ADMIN
        VENDEDOR
    }

    class Cliente {
        -Long id
        -String nome
        -String cpf
        -String email
        -String telefone
        -String endereco
        -LocalDateTime dataCadastro
    }

    class Produto {
        -Long id
        -String nome
        -String descricao
        -BigDecimal preco
        -Integer quantidadeEstoque
        -Integer estoqueMinimo
        -String categoria
        -String tamanho
        +temEstoqueSuficiente(qtd) boolean
        +estoqueAbaixoDoMinimo() boolean
    }

    class Venda {
        -Long id
        -LocalDateTime dataVenda
        -BigDecimal valorTotal
        -String status
        +adicionarItem(ItemVenda) void
        +recalcularValorTotal() void
    }

    class ItemVenda {
        -Long id
        -Integer quantidade
        -BigDecimal precoUnitario
        -BigDecimal subtotal
        +recalcularSubtotal() void
    }

    class ServicoCliente {
        +salvar(ClienteDTO) Cliente
        +excluir(Long) void
        +listarTodos() List~Cliente~
        +buscarPorNome(String) List~Cliente~
    }

    class ServicoProduto {
        +salvar(ProdutoDTO) Produto
        +excluir(Long) void
        +listarTodos() List~Produto~
        +debitarEstoque(Long, int) Produto
    }

    class ServicoVenda {
        +registrar(VendaDTO) Venda
        +listarTodas() List~Venda~
        +toDTO(Venda) VendaDTO
    }

    class ServicoUsuario {
        +autenticar(LoginDTO) Usuario
        +cadastrar(String, String, Perfil) Usuario
        +logout() void
    }

    class ServicoRelatorio {
        +gerar(TipoRelatorio, LocalDate, LocalDate, Long) RelatorioDTO
    }

    class FabricaRelatorio {
        <<utility>>
        +criar(TipoRelatorio) EstrategiaRelatorio
        +gerar(TipoRelatorio, LocalDate, LocalDate, Long) RelatorioDTO
    }

    class ConstrutorVenda {
        +comCliente(Cliente) ConstrutorVenda
        +comUsuario(Usuario) ConstrutorVenda
        +comData(LocalDateTime) ConstrutorVenda
        +adicionarItem(Produto, int) ConstrutorVenda
        +build() Venda
    }

    class GerenciadorSessao {
        <<Singleton>>
        -instancia GerenciadorSessao
        +getInstance() GerenciadorSessao
        +iniciarSessao(Usuario, String, long) void
        +encerrarSessao() void
        +sessaoAtiva() boolean
    }

    Usuario --> Perfil
    Venda "1" --> "1" Cliente
    Venda "1" --> "1" Usuario
    Venda "1" --> "*" ItemVenda
    ItemVenda "*" --> "1" Produto

    ServicoCliente ..> Cliente
    ServicoProduto ..> Produto
    ServicoVenda ..> Venda
    ServicoVenda ..> ConstrutorVenda
    ConstrutorVenda ..> Venda
    ConstrutorVenda ..> ItemVenda
    ServicoRelatorio ..> FabricaRelatorio
    GerenciadorSessao ..> Usuario
```

## Camadas representadas

| Camada        | Pacote              | Classes                                                                  |
|---------------|---------------------|--------------------------------------------------------------------------|
| Apresentacao  | `interface`                | `TelaLogin`, `TelaPrincipal`, `TelaClientes`, `TelaProdutos`, `TelaVendas`, `TelaRelatorios` |
| Controller    | `controlador`        | `ControladorCliente`, `ControladorProduto`, `ControladorVenda`, `ControladorUsuario`, `ControladorRelatorio` |
| Aplicacao     | `aplicacao`       | `ServicoCliente`, `ServicoProduto`, `ServicoVenda`, `ServicoUsuario`, `ServicoRelatorio` |
| Dominio       | `dominio.entidade`     | `Cliente`, `Produto`, `Venda`, `ItemVenda`, `Usuario`, `Perfil`          |
| Persistencia  | `repositorio`        | `RepositorioCliente`, `RepositorioProduto`, `RepositorioVenda`, `ItemRepositorioVenda`, `RepositorioUsuario` |
| Padroes       | `padrao.*`          | `FabricaRelatorio`, `EstrategiaRelatorio` (+ impls), `ConstrutorVenda`, `GerenciadorSessao` |
| DTOs          | `dto`               | `ClienteDTO`, `ProdutoDTO`, `VendaDTO`, `ItemVendaDTO`, `LoginDTO`, `RelatorioDTO` |
