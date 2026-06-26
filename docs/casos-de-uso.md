# Casos de Uso - SGC Retrato Brecho

```mermaid
flowchart LR
    A((Vendedor/Admin))
    subgraph Sistema
        UC1[UC01 - Autenticar no Sistema]
        UC2[UC02 - Cadastrar Cliente]
        UC3[UC03 - Editar Cliente]
        UC4[UC04 - Excluir Cliente]
        UC5[UC05 - Cadastrar Produto]
        UC6[UC06 - Editar Produto]
        UC7[UC07 - Excluir Produto]
        UC8[UC08 - Registrar Venda]
        UC9[UC09 - Listar Vendas]
        UC10[UC10 - Gerar Relatorio por Produto]
        UC11[UC11 - Gerar Relatorio por Cliente]
        UC12[UC12 - Gerar Relatorio por Periodo]
        UC13[UC13 - Grafico de Vendas Anuais]
        UC14[UC14 - Logout]
    end

    A --> UC1
    A --> UC2
    A --> UC3
    A --> UC4
    A --> UC5
    A --> UC6
    A --> UC7
    A --> UC8
    A --> UC9
    A --> UC10
    A --> UC11
    A --> UC12
    A --> UC13
    A --> UC14
```

## Descricao dos casos de uso

### UC01 - Autenticar no Sistema
- **Ator:** Vendedor / Admin
- **Pre-condicao:** usuario previamente cadastrado
- **Fluxo principal:**
  1. Usuario informa username e senha
  2. Sistema valida credenciais (BCrypt)
  3. Sistema gera token de sessao com expiracao de 60 minutos
  4. Sistema abre o painel principal
- **Fluxo alternativo:** credenciais invalidas -> mensagem de erro

### UC02 - Cadastrar Cliente
- **Ator:** Vendedor / Admin
- **Regras:** CPF unico, email valido

### UC03 - Editar Cliente
- **Ator:** Vendedor / Admin
- Seleciona um cliente na tabela e altera os campos

### UC04 - Excluir Cliente
- **Regra:** bloqueado se houver vendas registradas

### UC05 - Cadastrar Produto
- **Regras:** preco >= 0; estoque >= 0; estoque minimo configuravel

### UC06 - Editar Produto
- Permite alterar qualquer campo

### UC07 - Excluir Produto
- Sem vinculo com itens_venda

### UC08 - Registrar Venda
- Selecionar cliente, adicionar 1..N produtos, finalizar
- Valor total calculado automaticamente
- Estoque debitado apos confirmar
- Bloqueado se estoque insuficiente ou sem itens

### UC09 - Listar Vendas
- Exibe tabela com todas as vendas e seus itens

### UC10 - Gerar Relatorio por Produto
- Entrada: periodo (de/ate)
- Saida: tabela + grafico de barras com total vendido por produto

### UC11 - Gerar Relatorio por Cliente
- Entrada: periodo
- Saida: tabela + grafico de barras com total comprado por cliente

### UC12 - Gerar Relatorio por Periodo
- Entrada: periodo
- Saida: tabela + grafico com total vendido por dia

### UC13 - Grafico de Vendas Anuais
- Saida: grafico de **linha** com o total vendido em cada ano

### UC14 - Logout
- Encerra a sessao e retorna para a tela de login
