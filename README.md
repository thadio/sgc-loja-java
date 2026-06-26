# SGC Retrato Brecho

Sistema de Gestao Comercial (SGC) desenvolvido para a loja de roupas
vintage **Retrato Brecho**. Aplicacao desktop em Java com Spring Boot,
JPA/Hibernate, MySQL e interface Swing.

> Projeto academico - Arquitetura em Camadas, Design Patterns,
> versionamento Git e documentacao completa.

---

## 1. Stack tecnologica

| Camada               | Tecnologia                          |
|----------------------|-------------------------------------|
| Linguagem            | Java 21                             |
| Framework            | Spring Boot 3.3                     |
| Persistencia         | Spring Data JPA / Hibernate         |
| Banco de Dados       | MySQL 8+                            |
| Interface            | Swing (desktop)                     |
| API                  | Spring MVC / REST                   |
| Documentacao API     | OpenAPI + Swagger UI                |
| Graficos             | JFreeChart                          |
| Criptografia         | BCrypt (Spring Security Crypto)     |
| Build                | Maven                               |
| Versionamento        | Git + GitHub                        |

## 2. Como executar o projeto

### 2.1 Pre-requisitos
- **JDK 21** instalado e configurado (`JAVA_HOME`)
- **Maven 3.9+**
- **MySQL 8+** rodando localmente (porta 3306)
- IDE de sua preferencia (Eclipse, IntelliJ, VS Code)

### 2.2 Configurar o banco
1. Crie o banco executando o script:
   ```bash
   mysql -u root -p < db/script.sql
   ```
2. Ajuste usuario/senha do MySQL em
   `src/main/resources/application.properties`:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=root
   ```

### 2.3 Importar no Eclipse
1. **File > Import > Maven > Existing Maven Projects**
2. Selecione a pasta raiz do projeto (`sgc-retrato-brecho`)
3. Clique em **Finish**
4. Aguarde o Maven baixar as dependencias

### 2.4 Executar
- **Via Eclipse:** clique direito em `AplicacaoPrincipal.java` >
  **Run As > Java Application**
- **Via Maven:**
  ```bash
  mvn spring-boot:run
  ```

A tela de login sera aberta. Use:
- `admin` / `admin123` (perfil ADMIN)
- `vendedor` / `venda123` (perfil VENDEDOR)

Ao mesmo tempo, a API REST tambem ficara disponivel em:
- Status: `http://localhost:8080/api/status`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Mais exemplos de uso estao em `docs/api-rest.md`.

Para testar somente a API, sem abrir a janela Swing:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--sgc.swing.enabled=false
```

## 3. Estrutura do projeto

```
sgc-retrato-brecho/
|-- pom.xml
|-- README.md
|-- db/
|   |-- script.sql
|-- docs/
|   |-- documentacao-tecnica.md
|   |-- casos-de-uso.md
|   |-- diagrama-classes.md
|   |-- diagrama-banco.md
|   |-- manual-usuario.md
|-- src/main/java/com/retrato/brecho/sgc/
|   |-- AplicacaoPrincipal.java
|   |-- api/                 (Controllers REST + tratamento de erros HTTP)
|   |-- configuracao/        (InicializadorDados)
|   |-- controlador/         (Controladores - fachada para a UI)
|   |-- aplicacao/           (Servicos / Regras de negocio)
|   |-- dominio/
|   |   |-- entidade/        (Entidades JPA)
|   |   |-- excecao/         (Excecoes de dominio)
|   |-- repositorio/         (Spring Data JPA)
|   |-- dto/                 (Objetos de transferencia)
|   |-- padrao/
|   |   |-- singleton/       (GerenciadorSessao)
|   |   |-- fabrica/         (FabricaRelatorio)
|   |   |-- estrategia/      (EstrategiaRelatorio + 4 impls)
|   |   |-- construtor/      (ConstrutorVenda)
|   |-- interface/           (Telas Swing)
|       |-- util/            (UtilInterface)
|-- src/main/resources/
    |-- application.properties
```

## 4. Arquitetura em Camadas

```
   [UI Swing] -------+
                     |
                     v
              [Controller] ----> [Application/Service] ----> [Repository] ----> [MySQL]
                     ^
                     |
   [API REST] -------+
```

- **Apresentacao (UI):** telas Swing.
- **API REST:** endpoints HTTP em `/api/*`, documentados pelo OpenAPI.
- **Controller:** traduz chamadas da UI em chamadas de servico.
- **Aplicacao/Service:** regras de negocio.
- **Dominio:** entidades JPA e regras do modelo.
- **Persistencia:** Spring Data JPA (Repositories).

Importante: Swing e API usam os mesmos controladores e servicos. Isso evita
duplicar regra de negocio e garante que uma venda feita pela API debite estoque
do mesmo jeito que uma venda feita pela tela desktop.

## 5. Design Patterns utilizados

| Pattern     | Onde aplicado                                       | Justificativa |
|-------------|------------------------------------------------------|---------------|
| Repository  | `repositorio/*`                                      | Ja vem do Spring Data JPA |
| Singleton   | `padrao/singleton/GerenciadorSessao`                 | Uma unica sessao de usuario logado |
| Fabrica     | `padrao/fabrica/FabricaRelatorio`                    | Cria estrategias de relatorio |
| Estrategia  | `padrao/estrategia/EstrategiaRelatorio` (+ 4 impls)  | Algoritmos de relatorio intercambiaveis |
| DTO         | `dto/*`                                              | Desacopla UI das entidades JPA |
| Construtor  | `padrao/construtor/ConstrutorVenda`                  | Monta Venda complexa de forma fluente |

Detalhes em `docs/documentacao-tecnica.md`.

## 6. Funcionalidades

- Login com sessao e token (expiracao de 60 min)
- Cadastro, edicao, busca e exclusao de **clientes**
- Cadastro, edicao, busca e exclusao de **produtos** com alerta de estoque minimo
- Registro de **vendas** com multiplos itens, calculo automatico do total e debito em estoque
- **Relatorios** por produto, por cliente, por periodo e **grafico anual** (linha/barra)
- **API REST** para clientes, produtos, vendas, relatorios e status da aplicacao
- **Swagger UI / OpenAPI** para testar e documentar os endpoints localmente
- Bloqueios de regra de negocio:
  - CPF duplicado
  - Email invalido
  - Cliente com vendas nao pode ser removido
  - Preco negativo
  - Venda sem itens
  - Estoque insuficiente

## 7. Diagramas

- `docs/diagrama-classes.md` (Mermaid)
- `docs/diagrama-banco.md` (Mermaid ER)
- `docs/casos-de-uso.md`

## 8. Equipe / Autoria

Projeto academico - 
THÁDIO ROBLEDO QUEIROZ OLIVEIRA
THIAGO ROBERTO SOARES MARTINS
TIAGO DAMIÃO DOS SANTOS

