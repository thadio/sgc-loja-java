# Manual do Usuario - SGC Retrato Brecho

## 1. Apresentacao

O **SGC Retrato Brecho** e o sistema de gestao comercial da loja de
roupas vintage Retrato Brecho. Com ele voce controla clientes,
produtos, vendas, estoque e gera relatorios gerenciais.

## 2. Como iniciar

1. Execute o projeto (no Eclipse: clique direito em `AplicacaoPrincipal.java`
   > **Run As > Java Application**).
2. A tela de login sera exibida.
3. Informe usuario e senha:
   - **admin** / **admin123** (perfil Administrador)
   - **vendedor** / **venda123** (perfil Vendedor)

> Por padrao o sistema cria esses dois usuarios automaticamente na
> primeira execucao.

## 3. Tela principal (Menu Lateral)

Apos o login, voce ve um menu lateral com 4 modulos:

- **Clientes** - gerenciamento de clientes
- **Produtos** - gerenciamento de produtos e estoque
- **Vendas** - registro de vendas
- **Relatorios** - relatorios gerenciais

Ha tambem o botao **Sair**, que encerra a sessao.

## 4. Gestao de Clientes

A tela "Clientes" abre dentro da janela principal e oferece:

- **Listar todos** - exibe todos os clientes cadastrados.
- **Buscar por nome** - filtra clientes pelo nome (parcial, ignora
  maiusculas/minusculas).
- **Novo** - limpa o formulario para criar um novo cliente.
- **Salvar** - grava o cliente (novo ou alteracao).
- **Excluir** - remove o cliente selecionado.
- **Limpar** - limpa o formulario.

### Campos

| Campo     | Obrigatorio | Formato / Observacao                          |
|-----------|-------------|-----------------------------------------------|
| Nome      | Sim         | minimo 3 caracteres                            |
| CPF       | Sim         | 000.000.000-00 (com pontos e traco) - UNICO    |
| Email     | Nao         | formato email valido (nome@dominio)            |
| Telefone  | Nao         | (99) 99999-9999 ou (99) 9999-9999             |
| Endereco  | Nao         | texto livre ate 200 caracteres                 |

### Regras
- Nao e possivel cadastrar dois clientes com o mesmo CPF.
- Nao e possivel excluir cliente que tenha vendas registradas.

## 5. Gestao de Produtos

A tela "Produtos" oferece:

- **Listar todos**
- **Buscar por nome**
- **Abaixo do Estoque Minimo** - lista produtos cujo estoque atual
  e menor que o minimo configurado.
- **Novo / Salvar / Excluir / Limpar**

### Campos

| Campo         | Obrigatorio | Formato / Observacao                       |
|---------------|-------------|--------------------------------------------|
| Nome          | Sim         | minimo 2 caracteres                        |
| Descricao     | Nao         | texto livre ate 500 caracteres             |
| Preco (R$)    | Sim         | nao pode ser negativo (use ponto ou virgula)|
| Estoque       | Sim         | inteiro, >= 0                              |
| Estoque Min   | Sim         | inteiro, >= 0 (padrao 5)                   |
| Categoria     | Nao         | ex.: Camisa, Calca, Vestido                |
| Tamanho       | Nao         | P, M, G, GG, U                             |

## 6. Registro de Vendas

A tela "Vendas" permite registrar uma venda completa.

### Passo a passo
1. Selecione o **Cliente** na primeira caixa de selecao.
2. Selecione o **Produto** na segunda caixa.
3. Defina a **Quantidade** (use o spinner).
4. Clique em **Adicionar Item**. O item aparece na tabela ao centro.
   - Se o estoque for insuficiente, o sistema avisa.
5. Repita para cada produto da venda.
6. O **valor total** e atualizado em tempo real.
7. Clique em **Finalizar Venda** para gravar. O estoque e debitado
   automaticamente.
8. Caso queira cancelar, clique em **Limpar**.

### Regras
- Nao e permitido registrar venda sem itens.
- Nao e permitido vender mais do que o estoque disponivel.

## 7. Relatorios

A tela "Relatorios" tem 4 tipos:

| Tipo               | O que mostra                                  | Grafico        |
|--------------------|-----------------------------------------------|----------------|
| **Por Produto**    | Total vendido por produto no periodo           | Barras         |
| **Por Cliente**    | Total comprado por cliente no periodo          | Barras         |
| **Por Periodo**    | Total vendido por dia                          | Barras         |
| **Vendas Anuais**  | Total vendido agrupado por ano                 | Linha          |

### Como gerar
1. Escolha o tipo no combobox.
2. Informe o periodo (`AAAA-MM-DD` ate `AAAA-MM-DD`).
3. Clique em **Gerar Relatorio**.

Serao exibidos:
- Resumo textual (esquerda)
- Grafico (direita)

## 8. Logout

No menu lateral, clique em **Sair**. A sessao sera encerrada e a
tela de login voltara a ser exibida. Nenhuma sessao fica aberta.

## 9. Duvidas frequentes

**Esqueci a senha, o que faco?**
Edite diretamente no banco de dados, gerando um novo hash BCrypt para a
senha desejada. Em ambiente academico, voce pode apagar o usuario pelo
MySQL Workbench e deixa-lo ser recriado na inicializacao.

**Posso ter varios usuarios logados?**
Sim, mas cada estacao mantem sua propria sessao local (Singleton).

**Os dados sao apagados quando fecho o programa?**
Nao. Tudo fica persistido no MySQL.

**Como adiciono um novo tipo de relatorio?**
Crie uma nova classe implementando `EstrategiaRelatorio` e adicione o
tipo no enum `TipoRelatorio` + `FabricaRelatorio`.
