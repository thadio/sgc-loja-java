# Checklist de Entregas - SGC Retrato Brecho

## ENTREGA 1 (01/05) - Modelagem e Arquitetura

| Item                                            | Arquivo / Onde encontrar                                       |
|-------------------------------------------------|----------------------------------------------------------------|
| Descricao do sistema                            | `docs/documentacao-tecnica.md` - secao 1                      |
| Requisitos funcionais                           | `docs/documentacao-tecnica.md` - secao 2                      |
| Requisitos nao funcionais                       | `docs/documentacao-tecnica.md` - secao 3                      |
| Arquitetura proposta (5 camadas)                | `docs/documentacao-tecnica.md` - secao 4                      |
| Padroes de projeto escolhidos                   | `docs/documentacao-tecnica.md` - secao 5                      |
| Diagrama de Classes                             | `docs/diagrama-classes.md`                                    |
| Diagrama logico do banco                        | `docs/diagrama-banco.md`                                      |
| Script de criacao do banco                      | `db/script.sql`                                               |
| Banco integrado (Hibernate + MySQL)             | `src/main/resources/application.properties`                   |
| Repositorio GitHub criado                       | (link no README.md - secao 11)                                |

### Pontuacao da Entrega 1

| Criterio                                            | Pontos |
|-----------------------------------------------------|--------|
| Requisitos funcionais e nao funcionais              | 0,5    |
| Arquitetura em camadas                              | 0,5    |
| Diagrama de Classes                                 | 0,5    |
| Diagrama logico do banco                            | 0,5    |
| Arquitetura implementada                            | 1,0    |
| Integracao com banco de dados                       | 1,0    |
| Organizacao inicial no GitHub                       | 0,5    |
| **Total**                                           | **5,0**|

## ENTREGA 3 (26/06) - Sistema Completo

| Item                                            | Arquivo / Onde encontrar                                       |
|-------------------------------------------------|----------------------------------------------------------------|
| Sistema totalmente funcional                    | Codigo fonte em `src/main/java/com/retrato/brecho/sgc/`       |
| Integracao com Swing                            | Pacote `interface/` (6 telas)                                         |
| Registro de vendas funcionando                  | `interface/TelaVendas.java` + `aplicacao/ServicoVenda.java`         |
| Controle de estoque                             | `dominio/entidade/Produto.java` + `ServicoProduto.debitarEstoque`|
| Relatorios de vendas                            | `interface/TelaRelatorios.java` + 4 estrategias                       |
| Documentacao final completa                     | `docs/documentacao-tecnica.md` + `docs/manual-usuario.md`      |
| Projeto versionado no GitHub                    | (link no README.md - secao 11)                                |

### Pontuacao da Entrega 3

| Criterio                                            | Pontos |
|-----------------------------------------------------|--------|
| Interface - usabilidade, organizacao visual         | 1,6    |
| Regras de negocio                                   | 1,0    |
| Funcionamento geral                                 | 0,5    |
| Documentacao final                                  | 0,4    |
| Qualidade arquitetural                              | 0,5    |
| Entrega + Apresentacao (README + instrucoes)        | 1,0    |
| **Total**                                           | **5,0**|

## Requisitos Obrigatorios Atendidos

### Arquitetura em Camadas

| Camada                  | Pacote                                     |
|-------------------------|--------------------------------------------|
| Apresentacao (Swing)    | `interface`                                       |
| Controller              | `controlador`                               |
| Aplicacao / Servico     | `aplicacao`                              |
| Dominio (Entidades)     | `dominio.entidade`, `dominio.excecao`        |
| Persistencia (DAO/Repo) | `repositorio`                               |
| Banco de Dados          | MySQL (config em `resources/application.properties`) |

### Design Patterns (1 obrigatorio -> 6 entregues)

| Pattern     | Arquivo                                                 |
|-------------|---------------------------------------------------------|
| Repository  | `repositorio/*Repository.java`                           |
| Singleton   | `padrao/singleton/GerenciadorSessao.java`                 |
| Factory     | `padrao/factory/FabricaRelatorio.java`                 |
| Strategy    | `padrao/strategy/*Strategy.java`                       |
| DTO         | `dto/*DTO.java`                                         |
| Builder     | `padrao/builder/ConstrutorVenda.java`                     |

### Funcionalidades

| #  | Funcionalidade                                | Implementado em                                              |
|----|-----------------------------------------------|--------------------------------------------------------------|
| 1  | Gestao de Clientes                            | `TelaClientes`, `ControladorCliente`, `ServicoCliente`        |
| 2  | Gestao de Produtos                            | `TelaProdutos`, `ControladorProduto`, `ServicoProduto`        |
| 3  | Registro de Venda                             | `TelaVendas`, `ControladorVenda`, `ServicoVenda`, `ConstrutorVenda` |
| 4  | Autenticacao                                  | `TelaLogin`, `ControladorUsuario`, `ServicoUsuario`          |
| 5  | Relatorios                                    | `TelaRelatorios`, `ControladorRelatorio`, `ServicoRelatorio`  |

### Banco de Dados

Tabelas criadas em `db/script.sql` e gerenciadas pelo Hibernate:

- `usuarios`
- `clientes`
- `produtos`
- `vendas`
- `itens_venda`

### Documentacao

| Documento                       | Arquivo                          |
|---------------------------------|----------------------------------|
| Documentacao tecnica            | `docs/documentacao-tecnica.md`   |
| Casos de uso                    | `docs/casos-de-uso.md`           |
| Diagrama de Classes             | `docs/diagrama-classes.md`       |
| Diagrama logico do banco        | `docs/diagrama-banco.md`         |
| Manual do usuario               | `docs/manual-usuario.md`         |
| Guia de instalacao no Eclipse   | `docs/INSTALL-ECLIPSE.md`        |
| Script SQL                      | `db/script.sql`                  |
| README                          | `README.md`                      |
