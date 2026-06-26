# Guia de Instalacao no Eclipse

> Passo-a-passo para importar e rodar o **SGC Retrato Brecho** no
> Eclipse IDE. Tambem funciona para Spring Tool Suite (STS) e
> JBoss Developer Studio.

## 1. Pre-requisitos

| Item              | Versao recomendada                              |
|-------------------|-------------------------------------------------|
| JDK               | 21 (ou superior)                                |
| Eclipse           | 2024-06+ com suporte a Java 21                  |
| Maven             | 3.9+ (embutido no Eclipse com m2e)              |
| MySQL             | 8.0+ rodando localmente                         |

Confirme a versao do Java:

```bash
java -version
javac -version
```

## 2. Configurar o Java 21 no Eclipse

1. **Window > Preferences > Java > Installed JREs**
2. Clique em **Add... > Standard VM** e selecione o JDK 21.
3. Marque o JDK 21 como padrao.
4. **Window > Preferences > Java > Compiler** > selecione `21`.

## 3. Instalar plugins (caso ainda nao tenha)

- **m2e - Maven Integration for Eclipse** (geralmente ja vem).
- Opcional: **Spring Tools 4** (`Help > Eclipse Marketplace > Spring Tools 4`).

## 4. Importar o projeto

1. **File > Import...**
2. Expanda **Maven** > selecione **Existing Maven Projects** > **Next**.
3. Em **Root Directory**, aponte para a pasta `sgc-retrato-brecho/`.
4. Marque o `pom.xml` que aparece na lista.
5. Clique em **Finish**.

O Eclipse vai baixar as dependencias (pode demorar alguns minutos na
primeira vez - veja o progresso na barra inferior).

## 5. Configurar o banco MySQL

1. Inicie o MySQL (porta padrao 3306).
2. Crie o banco executando o script:
   ```bash
   mysql -u root -p < db/script.sql
   ```
3. Ajuste as credenciais em
   `src/main/resources/application.properties`:
   ```properties
   spring.datasource.username=SEU_USUARIO
   spring.datasource.password=SUA_SENHA
   ```

> O Hibernate tambem cria/atualiza as tabelas automaticamente
> (`spring.jpa.hibernate.ddl-auto=update`), entao se preferir pular o
> script SQL, basta deixar o MySQL vazio - as tabelas serao geradas
> na primeira execucao.

## 6. Executar

1. No **Package Explorer**, navegue ate
   `src/main/java/com/retrato/brecho/sgc/AplicacaoPrincipal.java`.
2. Clique direito > **Run As > Java Application**.
3. A tela de login sera aberta.
4. Use `admin` / `admin123` (ou `vendedor` / `venda123`).

## 7. Possiveis problemas

| Erro                                                                | Solucao                                                                      |
|---------------------------------------------------------------------|------------------------------------------------------------------------------|
| `Java compiler level does not match the version of the installed...`| Confirme que o JDK 21 esta como JRE padrao do projeto (Botao direito no projeto > Build Path > Configure). |
| `Communications link failure`                                       | MySQL nao esta rodando ou porta/credenciais erradas.                        |
| `Unknown database 'sgc_retrato_brecho'`                             | Rode o script SQL ou use `?createDatabaseIfNotExist=true` na URL (ja incluso). |
| Tela de login nao aparece                                           | Verifique o console: algum bean nao conseguiu inicializar.                   |
| `LazyInitializationException`                                       | Nao deve ocorrer: configuramos `spring.jpa.open-in-view=false` e usamos DTO. |

## 8. Estrutura no Eclipse

```
sgc-retrato-brecho
|-- src/main/java
|   `-- com.retrato.brecho.sgc
|       |-- AplicacaoPrincipal.java
|       |-- application/  (...Service.java)
|       |-- config/      (InicializadorDados.java)
|       |-- controller/   (...Controller.java)
|       |-- domain/
|       |   |-- entity/
|       |   `-- exception/
|       |-- dto/
|       |-- pattern/
|       |   |-- builder/
|       |   |-- factory/
|       |   |-- singleton/
|       |   `-- strategy/
|       |-- repository/
|       `-- ui/
|           `-- util/
|-- src/main/resources
|   `-- application.properties
|-- pom.xml
|-- README.md
|-- docs/
|-- db/
    `-- script.sql
```
