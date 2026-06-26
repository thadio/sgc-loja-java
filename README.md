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
   [UI Swing] ----> [Controller] ----> [Application/Service] ----> [Repository] ----> [MySQL]
                       ^                       |
                       |                       v
                       +-----[ DTO / Domain ]---+
```

- **Apresentacao (UI):** telas Swing.
- **Controller:** traduz chamadas da UI em chamadas de servico.
- **Aplicacao/Service:** regras de negocio.
- **Dominio:** entidades JPA e regras do modelo.
- **Persistencia:** Spring Data JPA (Repositories).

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

Projeto academico - substitua este campo pelos nomes da equipe.
