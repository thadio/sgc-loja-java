# Diagrama Logico do Banco de Dados

## Modelo Entidade-Relacionamento (Mermaid)

```mermaid
erDiagram
    USUARIOS {
        BIGINT id PK
        VARCHAR(50) username UK
        VARCHAR(100) senha
        VARCHAR(20) perfil
        DATETIME data_criacao
        DATETIME ultimo_acesso
        VARCHAR(100) token_sessao
        DATETIME token_expiracao
    }

    CLIENTES {
        BIGINT id PK
        VARCHAR(150) nome
        VARCHAR(14) cpf UK
        VARCHAR(120) email
        VARCHAR(20) telefone
        VARCHAR(200) endereco
        DATETIME data_cadastro
    }

    PRODUTOS {
        BIGINT id PK
        VARCHAR(150) nome
        VARCHAR(500) descricao
        DECIMAL(10,2) preco
        INT quantidade_estoque
        INT estoque_minimo
        VARCHAR(50) categoria
        VARCHAR(50) tamanho
        DATETIME data_cadastro
    }

    VENDAS {
        BIGINT id PK
        DATETIME data_venda
        BIGINT cliente_id FK
        BIGINT usuario_id FK
        DECIMAL(12,2) valor_total
        VARCHAR(30) status
    }

    ITENS_VENDA {
        BIGINT id PK
        BIGINT venda_id FK
        BIGINT produto_id FK
        INT quantidade
        DECIMAL(10,2) preco_unitario
        DECIMAL(12,2) subtotal
    }

    USUARIOS ||--o{ VENDAS : "registra"
    CLIENTES ||--o{ VENDAS : "realiza"
    VENDAS   ||--o{ ITENS_VENDA : "contem"
    PRODUTOS ||--o{ ITENS_VENDA : "composto por"
```

## Tabelas

| Tabela       | Descricao                                                       |
|--------------|------------------------------------------------------------------|
| `usuarios`   | Usuarios que acessam o sistema. Username unico.                 |
| `clientes`   | Clientes da loja. CPF unico.                                    |
| `produtos`   | Produtos a venda (roupas vintage).                              |
| `vendas`     | Cabecalho da venda (cliente, usuario, valor total, data).        |
| `itens_venda`| Itens que compoem cada venda (snapshot de preco).               |

## Chaves e constraints

- **PK:** `id` em todas as tabelas (AUTO_INCREMENT)
- **FK:**
  - `vendas.cliente_id` -> `clientes.id`
  - `vendas.usuario_id` -> `usuarios.id`
  - `itens_venda.venda_id` -> `vendas.id`
  - `itens_venda.produto_id` -> `produtos.id`
- **UK (unicidade):**
  - `usuarios.username`
  - `clientes.cpf`
- **CHECK (via validacao na aplicacao):**
  - `produtos.preco >= 0`
  - `produtos.quantidade_estoque >= 0`
  - `itens_venda.quantidade > 0`

## Normalizacao

O modelo esta na **3FN**:
- Cada atributo depende da chave inteira (1FN).
- Nao ha dependencia parcial (2FN).
- Nao ha dependencia transitiva entre atributos nao-chave (3FN).

`itens_venda` armazena o `preco_unitario` no momento da venda (desnormalizacao
intencional para preservar historico).
