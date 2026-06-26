# Documentacao Tecnica - SGC Retrato Brecho

> Documento tecnico detalhado descrevendo a arquitetura, os design
> patterns utilizados, as justificativas de decisao, diagramas e
> instrucoes de execucao.

---

## 1. Descricao do sistema

O **SGC Retrato Brecho** e um sistema de gestao comercial desktop
desenvolvido para a loja de roupas vintage "Retrato Brecho". O sistema
centraliza o cadastro de clientes, produtos, o registro de vendas, a
gestao de estoque, autenticacao de usuarios e a geracao de relatorios
gerenciais.

O sistema foi pensado para uso interno da loja, em uma unica estacao
(mono-usuario) ou em um pequeno numero de estacoes conectadas ao mesmo
banco MySQL.

## 2. Requisitos funcionais

| ID  | Requisito                                                                                   |
|-----|---------------------------------------------------------------------------------------------|
| RF1 | Cadastrar, editar, consultar e excluir **clientes**                                         |
| RF2 | Garantir CPF unico e email valido no cadastro de clientes                                   |
| RF3 | Impedir a exclusao de cliente que possua vendas registradas                                 |
| RF4 | Cadastrar, editar, consultar e excluir **produtos**                                         |
| RF5 | Validar preco nao-negativo e controlar estoque minimo                                       |
| RF6 | Bloquear venda quando nao houver estoque suficiente                                         |
| RF7 | Registrar **vendas** com multiplos itens, calculando o total automaticamente                |
| RF8 | Debitar estoque ao concluir uma venda                                                       |
| RF9 | Autenticar **usuarios** com senha criptografada e token de sessao com expiracao            |
| RF10| Gerar **relatorios** por produto, por cliente, por periodo e grafico anual                  |
| RF11| Listar todos os registros (clientes, produtos, vendas)                                      |

## 3. Requisitos nao-funcionais

| ID   | Requisito                                                                  |
|------|-----------------------------------------------------------------------------|
| RNF1 | Desenvolvido em Java 21 com Spring Boot 3                                  |
| RNF2 | Persistencia via Spring Data JPA / Hibernate                               |
| RNF3 | Banco MySQL 8+                                                              |
| RNF4 | Interface Swing (desktop)                                                   |
| RNF5 | Senhas criptografadas com BCrypt (Spring Security Crypto)                   |
| RNF6 | Arquitetura em camadas (Apresentacao, Controller, Service, Dominio, Repo)   |
| RNF7 | Uso de pelo menos 1 design pattern (sao usados 6)                           |
| RNF8 | Versionamento no GitHub com commits semanticos                             |
| RNF9 | Codigo organizado por pacotes seguindo convencoes do Spring                 |
| RNF10| Documentacao tecnica + manual do usuario                                    |

## 4. Arquitetura proposta

A aplicacao segue o padrao **Layered Architecture** com cinco camadas:

```
  +----------------------------------------------------------+
  |                  Apresentacao (Swing)                     |   <-- Telas
  +----------------------------------------------------------+
                            |
                            v
  +----------------------------------------------------------+
  |                Controller (fachada)                       |   <-- Orquestra casos de uso
  +----------------------------------------------------------+
                            |
                            v
  +----------------------------------------------------------+
  |     Aplicacao / Service (regras de negocio)               |   <-- Validacoes, transacoes
  +----------------------------------------------------------+
            |                                |
            v                                v
  +-------------------+         +-----------------------------+
  | Dominio (entidades)        | Repositorio (JPA)           |
  +-------------------+         +-----------------------------+
                                            |
                                            v
                                    +---------------+
                                    | MySQL         |
                                    +---------------+
```

### 4.1 Camada de Apresentacao
- Pacote `interface/`. Implementa todas as telas Swing (`JInternalFrame`).
- Nao acessa repositories diretamente; sempre passa pelo Controller.
- Captura exceptions e exibe `JOptionPane` amigaveis ao usuario.

### 4.2 Camada de Controller
- Pacote `controlador/`. Sao `@Component` do Spring, funcionando como
  fachada para a UI.
- Conhecem os Servicos e fazem a conversao DTO <-> Entidade quando
  necessario.

### 4.3 Camada de Aplicacao / Servico
- Pacote `aplicacao/`. Implementa as **regras de negocio** e
  controla transacoes com `@Transactional`.
- Valida regras como CPF duplicado, estoque insuficiente, etc.

### 4.4 Camada de Dominio
- Pacote `dominio/entidade/`. Modela o problema: `Cliente`, `Produto`,
  `Venda`, `ItemVenda`, `Usuario`, `Perfil`.
- Excecoes de dominio em `dominio/excecao/`.

### 4.5 Camada de Persistencia
- Pacote `repositorio/`. Interfaces `JpaRepository` do Spring Data.
- Queries customizadas em JPQL quando necessario.

## 5. Design Patterns utilizados

### 5.1 Repository
- **Onde:** pacote `repositorio/`.
- **Por que:** abstrai o acesso a dados; ja e o padrao do Spring Data
  JPA. Os Servicos nao conhecem SQL/Hibernate.
- **Beneficios:** baixo acoplamento com a tecnologia de persistencia,
  substituicao facilitada (ex.: trocar MySQL por Postgres).

### 5.2 Singleton
- **Onde:** `padrao/singleton/GerenciadorSessao`.
- **Por que:** garantir uma unica instancia da sessao do usuario
  logado, acessivel por qualquer tela Swing.
- **Beneficios:** controle centralizado do estado de autenticacao,
  lazy initialization, thread-safe.

### 5.3 Factory
- **Onde:** `padrao/fabrica/FabricaRelatorio`.
- **Por que:** isolar a criacao das estrategias de relatorio. A UI
  chama `FabricaRelatorio.criar(TipoRelatorio.POR_PRODUTO)` sem
  precisar de `if/else`.
- **Beneficios:** facilita adicionar novos tipos de relatorio sem
  alterar a UI; atende ao Open/Closed Principle.

### 5.4 Strategy
- **Onde:** `padrao/estrategia/`.
- **Por que:** cada tipo de relatorio e uma variacao do mesmo
  algoritmo (gerarRelatorio). Strategy permite trocar dinamicamente.
- **Beneficios:** estrategias testaveis isoladamente, facil
  manutencao e extensao.

### 5.5 DTO
- **Onde:** pacote `dto/`.
- **Por que:** desacoplar a representacao persistida da
  representacao trafegada ate a UI.
- **Beneficios:** evita expor entidades JPA para a camada de
  apresentacao; reduz acoplamento; protege contra lazy loading
  exceptions.

### 5.6 Builder
- **Onde:** `padrao/construtor/ConstrutorVenda`.
- **Por que:** `Venda` agrega varios itens + cliente + usuario; o
  construtor telescopico ficaria ilegivel.
- **Beneficios:** chamadas fluentes legiveis
  (`new ConstrutorVenda().comCliente(c).comUsuario(u).adicionarItem(...).build()`);
  separa a construcao da representacao.

## 6. Justificativa das decisoes tecnicas

| Decisao                                    | Justificativa                                                                 |
|--------------------------------------------|-------------------------------------------------------------------------------|
| **Spring Boot 3 + Java 21**                | Stack requisitada; permite usar records, pattern matching e LTS recentes.    |
| **MySQL 8**                                | Banco gratuito, amplamente conhecido, suporta bem o volume de um brecho.     |
| **Spring Data JPA**                        | Reduz boilerplate; ja entrega o padrao Repository pronto.                    |
| **Swing (nao Web)**                        | Atende ao requisito de interface grafica desktop; mais simples para 1 loja. |
| **BCrypt para senhas**                     | Algoritmo recomendado pelo Spring Security; resistente a rainbow tables.      |
| **Token de sessao com expiracao**          | Requisito explicito; protege contra uso prolongado apos logout.                |
| **Builder + Strategy + Factory**           | Composicao natural: Builder monta o objeto, Strategy calcula, Factory cria.   |
| **JFreeChart**                             | Biblioteca madura e gratuita para graficos em Swing.                          |
| **Maven**                                  | Padrao da industria; integracao direta com o Eclipse.                         |

## 7. Diagrama de Dominio

```mermaid
classDiagram
    class Usuario {
        +Long id
        +String username
        +String senha
        +Perfil perfil
        +LocalDateTime dataCriacao
        +LocalDateTime ultimoAcesso
        +String tokenSessao
        +LocalDateTime tokenExpiracao
    }

    class Cliente {
        +Long id
        +String nome
        +String cpf
        +String email
        +String telefone
        +String endereco
    }

    class Produto {
        +Long id
        +String nome
        +String descricao
        +BigDecimal preco
        +Integer quantidadeEstoque
        +Integer estoqueMinimo
        +String categoria
        +String tamanho
        +temEstoqueSuficiente()
        +estoqueAbaixoDoMinimo()
    }

    class Venda {
        +Long id
        +LocalDateTime dataVenda
        +BigDecimal valorTotal
        +String status
        +adicionarItem()
        +recalcularValorTotal()
    }

    class ItemVenda {
        +Long id
        +Integer quantidade
        +BigDecimal precoUnitario
        +BigDecimal subtotal
        +recalcularSubtotal()
    }

    Usuario "1" --> "*" Venda : registra
    Cliente "1" --> "*" Venda : realiza
    Venda    "1" --> "*" ItemVenda : contem
    Produto  "1" --> "*" ItemVenda : eh vendido em
```

## 8. Diagrama de Classes (camadas)

```mermaid
classDiagram
    class TelaLogin
    class TelaPrincipal
    class TelaClientes
    class TelaProdutos
    class TelaVendas
    class TelaRelatorios

    class ControladorCliente
    class ControladorProduto
    class ControladorVenda
    class ControladorUsuario
    class ControladorRelatorio

    class ServicoCliente
    class ServicoProduto
    class ServicoVenda
    class ServicoUsuario
    class ServicoRelatorio

    class RepositorioCliente
    class RepositorioProduto
    class RepositorioVenda
    class RepositorioUsuario
    class ItemRepositorioVenda

    class Cliente
    class Produto
    class Venda
    class ItemVenda
    class Usuario

    TelaLogin --> ControladorUsuario
    TelaPrincipal --> ControladorUsuario
    TelaClientes --> ControladorCliente
    TelaProdutos --> ControladorProduto
    TelaVendas --> ControladorVenda
    TelaVendas --> ControladorCliente
    TelaVendas --> ControladorProduto
    TelaRelatorios --> ControladorRelatorio

    ControladorCliente --> ServicoCliente
    ControladorProduto --> ServicoProduto
    ControladorVenda --> ServicoVenda
    ControladorUsuario --> ServicoUsuario
    ControladorRelatorio --> ServicoRelatorio

    ServicoCliente --> RepositorioCliente
    ServicoProduto --> RepositorioProduto
    ServicoVenda --> RepositorioVenda
    ServicoVenda --> RepositorioCliente
    ServicoVenda --> RepositorioProduto
    ServicoVenda --> RepositorioUsuario
    ServicoVenda --> ServicoProduto
    ServicoRelatorio --> RepositorioVenda

    RepositorioCliente --> Cliente
    RepositorioProduto --> Produto
    RepositorioVenda --> Venda
    RepositorioUsuario --> Usuario
```

## 9. Diagrama Logico do Banco

```mermaid
erDiagram
    USUARIOS {
        BIGINT id PK
        VARCHAR username
        VARCHAR senha
        VARCHAR perfil
        DATETIME data_criacao
        DATETIME ultimo_acesso
        VARCHAR token_sessao
        DATETIME token_expiracao
    }

    CLIENTES {
        BIGINT id PK
        VARCHAR nome
        VARCHAR cpf UK
        VARCHAR email
        VARCHAR telefone
        VARCHAR endereco
        DATETIME data_cadastro
    }

    PRODUTOS {
        BIGINT id PK
        VARCHAR nome
        VARCHAR descricao
        DECIMAL preco
        INT quantidade_estoque
        INT estoque_minimo
        VARCHAR categoria
        VARCHAR tamanho
        DATETIME data_cadastro
    }

    VENDAS {
        BIGINT id PK
        DATETIME data_venda
        BIGINT cliente_id FK
        BIGINT usuario_id FK
        DECIMAL valor_total
        VARCHAR status
    }

    ITENS_VENDA {
        BIGINT id PK
        BIGINT venda_id FK
        BIGINT produto_id FK
        INT quantidade
        DECIMAL preco_unitario
        DECIMAL subtotal
    }

    USUARIOS ||--o{ VENDAS : registra
    CLIENTES ||--o{ VENDAS : compra
    VENDAS   ||--o{ ITENS_VENDA : contem
    PRODUTOS ||--o{ ITENS_VENDA : compoe
```

## 10. Instrucoes de execucao

1. Instalar JDK 21 e Maven 3.9+
2. Subir o MySQL (porta 3306)
3. Rodar `mysql -u root -p < db/script.sql`
4. Ajustar credenciais em `src/main/resources/application.properties`
5. No Eclipse: **File > Import > Existing Maven Projects** > selecione a pasta
6. Clicar direito em `AplicacaoPrincipal.java` > **Run As > Java Application**
7. Login: `admin` / `admin123`

## 11. Repositorio GitHub

Incluir link do repositorio aqui (ex.: `https://github.com/equipe/sgc-retrato-brecho`).
