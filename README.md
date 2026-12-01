# Baozi Store - API REST

API REST simples para controle de clientes, produtos e pedidos da Baozi Store (loja de pãozinho chinês).

**Tecnologias:** Java 21, Spring Boot 4.2, Spring Data JPA, H2, Postman.

## Estrutura

```
src/main/java/br/com/baozistore
├── BaozistoreApplication.java
├── model         -> Cliente, Produto, Pedido (entidades JPA)
├── repository    -> ClienteRepository, ProdutoRepository, PedidoRepository
├── controller    -> ClienteController, ProdutoController, PedidoController
└── dto           -> PedidoRequest (JSON de entrada do pedido)

docs
├── BaoziStore.postman_collection.json   -> coleção pronta para importar no Postman
└── diagrama-caso-de-uso.svg             -> diagrama de caso de uso UML
```

## Como executar

**Requisitos:** JDK 21+. Não é preciso instalar o Maven: o projeto já traz o Maven Wrapper (`mvnw`). Também dá para rodar a classe `BaozistoreApplication` em uma IDE como IntelliJ, Eclipse ou VS Code com suporte a Spring Boot.

Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run
```

Linux / macOS:

```bash
./mvnw spring-boot:run
```

A API sobe em http://localhost:8080. Ela usa o banco H2 em arquivo (não precisa instalar nada), e os dados ficam salvos na pasta `data/` mesmo depois de reiniciar a API. Para zerar o banco e fazer os IDs voltarem a 1, pare a API e apague a pasta `data/`.

Console do H2: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./data/baozistore`, usuário `sa`, senha vazia).

## Entidades

| Entidade | Campos |
|---|---|
| Cliente | `id` (Long), `nome` (String), `clienteDesde` (LocalDate) |
| Produto | `id` (Long), `nome` (String), `preco` (BigDecimal), `estoque` (Boolean) |
| Pedido | `id` (Long), `clienteId` (Long), `produtoId` (Long), `quantidade` (Integer) |

No banco, a tabela `pedido` tem as chaves estrangeiras `cliente_id` e `produto_id`: um cliente pode fazer vários pedidos e um produto pode estar em vários pedidos. Na resposta JSON, o pedido mostra o cliente e o produto completos.

## Endpoints

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| POST | /clientes | Criar cliente | 201 |
| GET | /clientes/{id} | Consultar por ID | 200 |
| GET | /clientes | Listar todos | 200 |
| PUT | /clientes/{id} | Atualizar (opcional) | 200 |
| DELETE | /clientes/{id} | Apagar | 204 |
| POST | /produtos | Criar produto | 201 |
| GET | /produtos/{id} | Consultar por ID | 200 |
| GET | /produtos | Listar todos | 200 |
| PUT | /produtos/{id} | Atualizar (opcional) | 200 |
| DELETE | /produtos/{id} | Apagar | 204 |
| POST | /pedidos | Criar pedido | 201 |
| GET | /pedidos/{id} | Consultar por ID | 200 |
| GET | /pedidos | Listar todos | 200 |
| PUT | /pedidos/{id} | Atualizar (opcional) | 200 |
| DELETE | /pedidos/{id} | Apagar | 204 |

**Erros:**
- 404 quando o ID não existe.
- 400 quando o JSON é inválido ou quando o pedido referencia um `clienteId`/`produtoId` inexistente.
- 409 ao tentar apagar um cliente ou produto que ainda tem pedidos (apague o pedido antes).

## Roteiro para os prints do Postman

A forma mais fácil é importar `docs/BaoziStore.postman_collection.json` no Postman (**Import**): todas as requisições abaixo já vêm prontas.

Se for montar as requisições na mão, use **Body > raw > JSON** em todas as que têm corpo. Execute nesta ordem (com o banco vazio, os IDs serão 1).

**1) POST** http://localhost:8080/clientes

```json
{
  "nome": "Gabriel3999592",
  "clienteDesde": "2026-11-30"
}
```

**2) POST** http://localhost:8080/produtos

```json
{
  "nome": "Baozi de Porco",
  "preco": 8.50,
  "estoque": true
}
```

**3) POST** http://localhost:8080/pedidos

```json
{
  "clienteId": 1,
  "produtoId": 1,
  "quantidade": 6
}
```

**4) GET geral:** `GET /clientes`, `GET /produtos`, `GET /pedidos`

**5) GET por ID:** `GET /clientes/1`, `GET /produtos/1`, `GET /pedidos/1`

**6) DELETE:** `DELETE /pedidos/1` -> 204 No Content. Depois, `GET /pedidos` mostra a lista sem o pedido (e `GET /pedidos/1` retorna 404). Se quiser, repita com `/clientes/1` e `/produtos/1`.
