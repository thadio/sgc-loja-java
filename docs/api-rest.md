# API REST - SGC Retrato Brecho

Esta documentacao explica como testar a API REST adicionada ao sistema.
A aplicacao continua sendo Swing, mas agora tambem sobe um servidor HTTP local
com Spring Boot.

## 1. Como iniciar

Execute a aplicacao normalmente:

```bash
mvn spring-boot:run
```

Ou pelo Eclipse:

```text
Run As > Java Application em AplicacaoPrincipal.java
```

Quando a tela Swing abrir, a API tambem estara ativa na porta `8080`.

Se quiser testar somente a API, sem abrir a janela Swing:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--sgc.swing.enabled=false
```

## 2. Links principais

| Recurso | URL |
|---------|-----|
| Status da API | `http://localhost:8080/api/status` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |
| OpenAPI YAML | `http://localhost:8080/v3/api-docs.yaml` |

Use o Swagger UI para testar endpoints pelo navegador, sem instalar Postman.

## 3. Endpoints disponiveis

### Clientes

| Metodo | Endpoint | Uso |
|--------|----------|-----|
| GET | `/api/clientes` | Lista clientes |
| GET | `/api/clientes?nome=maria` | Busca por nome |
| GET | `/api/clientes/{id}` | Busca por id |
| POST | `/api/clientes` | Cria cliente |
| PUT | `/api/clientes/{id}` | Atualiza cliente |
| DELETE | `/api/clientes/{id}` | Remove cliente |

Criar cliente:

```bash
curl -X POST http://localhost:8080/api/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Cliente API",
    "cpf": "111.222.333-44",
    "email": "cliente.api@email.com",
    "telefone": "(11) 99999-0000",
    "endereco": "Rua da API, 100"
  }'
```

### Produtos

| Metodo | Endpoint | Uso |
|--------|----------|-----|
| GET | `/api/produtos` | Lista produtos |
| GET | `/api/produtos?nome=camisa` | Busca por nome |
| GET | `/api/produtos?abaixoEstoqueMinimo=true` | Lista produtos com estoque baixo |
| GET | `/api/produtos/{id}` | Busca por id |
| POST | `/api/produtos` | Cria produto |
| PUT | `/api/produtos/{id}` | Atualiza produto |
| DELETE | `/api/produtos/{id}` | Remove produto |

Criar produto:

```bash
curl -X POST http://localhost:8080/api/produtos \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Bolsa Vintage API",
    "descricao": "Produto criado via API REST",
    "preco": 79.90,
    "quantidadeEstoque": 5,
    "estoqueMinimo": 2,
    "categoria": "Acessorio",
    "tamanho": "Unico"
  }'
```

### Vendas

| Metodo | Endpoint | Uso |
|--------|----------|-----|
| GET | `/api/vendas` | Lista vendas |
| GET | `/api/vendas/{id}` | Busca venda por id |
| POST | `/api/vendas` | Registra venda e debita estoque |

Registrar venda:

```bash
curl -X POST http://localhost:8080/api/vendas \
  -H "Content-Type: application/json" \
  -d '{
    "clienteId": 1,
    "usuarioId": 1,
    "itens": [
      {
        "produtoId": 1,
        "quantidade": 1
      }
    ]
  }'
```

Observacoes:

- `clienteId` deve existir em `/api/clientes`.
- `usuarioId` deve existir no banco. Na carga inicial, normalmente `admin` e
  `vendedor` sao criados.
- O valor total nao precisa ser enviado. O servico calcula.
- O estoque e debitado pela mesma regra usada na tela Swing.

### Relatorios

| Metodo | Endpoint | Uso |
|--------|----------|-----|
| GET | `/api/relatorios` | Gera relatorio por periodo por padrao |
| GET | `/api/relatorios?tipo=POR_PRODUTO` | Total por produto |
| GET | `/api/relatorios?tipo=POR_CLIENTE` | Total por cliente |
| GET | `/api/relatorios?tipo=POR_PERIODO` | Total por dia |
| GET | `/api/relatorios?tipo=VENDAS_ANUAIS` | Total por ano |

Gerar relatorio por periodo:

```bash
curl "http://localhost:8080/api/relatorios?tipo=POR_PERIODO&inicio=2026-01-01&fim=2026-12-31"
```

Gerar relatorio por cliente:

```bash
curl "http://localhost:8080/api/relatorios?tipo=POR_CLIENTE&inicio=2026-01-01&fim=2026-12-31&clienteId=1"
```

## 4. Formato de erro

Quando houver erro, a API retorna JSON padronizado:

```json
{
  "dataHora": "2026-06-25T20:30:00",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Campos invalidos na requisicao.",
  "caminho": "/api/clientes",
  "campos": {
    "cpf": "CPF deve estar no formato 000.000.000-00"
  }
}
```

## 5. Como a API se relaciona com o Swing

A API nao substitui a interface desktop. Ela e uma segunda porta de entrada
para a mesma aplicacao:

```text
Swing ----+
          +--> Controladores --> Servicos --> Repositorios --> MySQL
API  -----+
```

Isso significa que:

- Um cliente criado pela API aparece na tela Swing.
- Uma venda feita pela API debita estoque para a tela Swing.
- Os relatorios da API usam as mesmas estrategias da tela de relatorios.
