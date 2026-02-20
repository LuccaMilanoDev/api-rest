# API de Tabela Tarifária de Água

API REST para gerenciar e calcular tarifas de água com base em categorias de consumidores e faixas de consumo progressivas. O sistema é totalmente parametrizável — todas as faixas e valores são armazenados no banco de dados.

---

## Pré-requisitos

| Tecnologia | Versão mínima |
|---|---|
| **Java** | 21 |
| **Gradle** | 8+ (ou use o wrapper `./gradlew` incluso) |
| **PostgreSQL** | 16+ |
| **Docker** *(opcional)* | 24+ (para subir o banco via `docker-compose`) |

---

## Configuração do Banco de Dados

### Opção 1 — Docker Compose (recomendado)

O projeto inclui um `docker-compose.yml` que sobe um PostgreSQL pronto para uso:

```bash
docker compose up -d
```

Isso cria automaticamente:
- **Host:** `localhost:5432`
- **Database:** `tabela_tarifaria`
- **Usuário:** `postgres`
- **Senha:** `postgres`

### Opção 2 — PostgreSQL local

Se já tiver o PostgreSQL instalado, crie o banco manualmente:

```sql
CREATE DATABASE tabela_tarifaria;
```

As credenciais padrão estão em `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/tabela_tarifaria
spring.datasource.username=postgres
spring.datasource.password=postgres
```

> As tabelas são criadas automaticamente pelo Hibernate (`ddl-auto=update`). Não é necessário rodar scripts SQL.

---

## Instalação e Execução

```bash
# 1. Clone o repositório
git clone <url-do-repositorio>
cd api-rest

# 2. Suba o banco de dados (se usando Docker)
docker compose up -d

# 3. Compile e execute a aplicação
./gradlew bootRun
```

A API estará disponível em `http://localhost:8080`.

---

## Endpoints da API

### 1. Criar Tabela Tarifária

Cria uma tabela tarifária completa com todas as categorias e suas faixas de consumo.

- **URL:** `POST /api/tabelas-tarifarias`
- **Content-Type:** `application/json`

#### Parâmetros do Body

| Campo | Tipo | Obrigatório | Descrição |
|---|---|---|---|
| `nome` | String | Sim | Nome identificador da tabela |
| `dataVigencia` | String (YYYY-MM-DD) | Sim | Data de vigência da tabela |
| `categorias` | Array | Sim | Lista de categorias com suas faixas |
| `categorias[].categoria` | String | Sim | Tipo: `COMERCIAL`, `INDUSTRIAL`, `PARTICULAR` ou `PUBLICO` |
| `categorias[].faixas` | Array | Sim | Faixas de consumo da categoria |
| `categorias[].faixas[].inicio` | Integer | Sim | Início da faixa em m³ (primeira faixa deve ser 0) |
| `categorias[].faixas[].fim` | Integer | Sim | Fim da faixa em m³ |
| `categorias[].faixas[].valorUnitario` | BigDecimal | Sim | Valor por m³ nesta faixa (R$/m³) |

#### Regras de Validação das Faixas

- A primeira faixa **deve** iniciar em `0`
- O `inicio` deve ser menor que o `fim`
- As faixas devem ser **contíguas** (sem lacunas entre elas)
- As faixas **não podem** ter intervalos sobrepostos

#### Request

```http
POST http://localhost:8080/api/tabelas-tarifarias
Content-Type: application/json
```

```json
{
  "nome": "Tabela 2025",
  "dataVigencia": "2025-01-01",
  "categorias": [
    {
      "categoria": "INDUSTRIAL",
      "faixas": [
        { "inicio": 0,  "fim": 10,   "valorUnitario": 1.00 },
        { "inicio": 11, "fim": 20,   "valorUnitario": 2.00 },
        { "inicio": 21, "fim": 30,   "valorUnitario": 3.00 },
        { "inicio": 31, "fim": 9999, "valorUnitario": 5.00 }
      ]
    },
    {
      "categoria": "COMERCIAL",
      "faixas": [
        { "inicio": 0,  "fim": 10,   "valorUnitario": 1.50 },
        { "inicio": 11, "fim": 20,   "valorUnitario": 2.50 },
        { "inicio": 21, "fim": 30,   "valorUnitario": 4.00 },
        { "inicio": 31, "fim": 9999, "valorUnitario": 6.00 }
      ]
    },
    {
      "categoria": "PARTICULAR",
      "faixas": [
        { "inicio": 0,  "fim": 10,   "valorUnitario": 0.80 },
        { "inicio": 11, "fim": 20,   "valorUnitario": 1.50 },
        { "inicio": 21, "fim": 30,   "valorUnitario": 2.50 },
        { "inicio": 31, "fim": 9999, "valorUnitario": 4.00 }
      ]
    },
    {
      "categoria": "PUBLICO",
      "faixas": [
        { "inicio": 0,  "fim": 10,   "valorUnitario": 0.50 },
        { "inicio": 11, "fim": 20,   "valorUnitario": 1.00 },
        { "inicio": 21, "fim": 30,   "valorUnitario": 1.50 },
        { "inicio": 31, "fim": 9999, "valorUnitario": 2.00 }
      ]
    }
  ]
}
```

#### Response — `201 Created`

```json
{
  "id": 1,
  "nome": "Tabela 2025",
  "dataVigencia": "2025-01-01",
  "categorias": [
    {
      "categoria": "INDUSTRIAL",
      "faixas": [
        { "inicio": 0,  "fim": 10,   "valorUnitario": 1.00 },
        { "inicio": 11, "fim": 20,   "valorUnitario": 2.00 },
        { "inicio": 21, "fim": 30,   "valorUnitario": 3.00 },
        { "inicio": 31, "fim": 9999, "valorUnitario": 5.00 }
      ]
    },
    {
      "categoria": "COMERCIAL",
      "faixas": [
        { "inicio": 0,  "fim": 10,   "valorUnitario": 1.50 },
        { "inicio": 11, "fim": 20,   "valorUnitario": 2.50 },
        { "inicio": 21, "fim": 30,   "valorUnitario": 4.00 },
        { "inicio": 31, "fim": 9999, "valorUnitario": 6.00 }
      ]
    }
  ]
}
```

---

### 2. Listar Tabelas Tarifárias

Retorna todas as tabelas tarifárias cadastradas.

- **URL:** `GET /api/tabelas-tarifarias`

#### Request

```http
GET http://localhost:8080/api/tabelas-tarifarias
```

Sem parâmetros.

#### Response — `200 OK`

```json
[
  {
    "id": 1,
    "nome": "Tabela 2025",
    "dataVigencia": "2025-01-01",
    "categorias": [
      {
        "categoria": "INDUSTRIAL",
        "faixas": [
          { "inicio": 0,  "fim": 10,   "valorUnitario": 1.00 },
          { "inicio": 11, "fim": 20,   "valorUnitario": 2.00 },
          { "inicio": 21, "fim": 30,   "valorUnitario": 3.00 },
          { "inicio": 31, "fim": 9999, "valorUnitario": 5.00 }
        ]
      }
    ]
  }
]
```

---

### 3. Excluir Tabela Tarifária

Remove uma tabela tarifária e todas as suas categorias/faixas associadas.

- **URL:** `DELETE /api/tabelas-tarifarias/{id}`

| Parâmetro | Tipo | Local | Descrição |
|---|---|---|---|
| `id` | Long | Path | ID da tabela tarifária a ser excluída |

#### Request

```http
DELETE http://localhost:8080/api/tabelas-tarifarias/1
```

#### Response — `204 No Content`

Sem corpo de resposta.

---

### 4. Calcular Valor a Pagar

Calcula o valor a pagar com base na categoria e consumo informados, aplicando a **lógica progressiva por faixas**.

- **URL:** `POST /api/calculos?tabelaId={id}`
- **Content-Type:** `application/json`

| Parâmetro | Tipo | Local | Obrigatório | Descrição |
|---|---|---|---|---|
| `tabelaId` | Long | Query Param | Sim | ID da tabela tarifária a ser utilizada |
| `categoria` | String | Body | Sim | Categoria: `COMERCIAL`, `INDUSTRIAL`, `PARTICULAR` ou `PUBLICO` |
| `consumo` | Integer | Body | Sim | Consumo em m³ (valor inteiro >= 0) |

#### Como funciona o cálculo progressivo

O consumo é "fatiado" entre as faixas cadastradas. Cada faixa cobra apenas pelos m³ consumidos dentro dela:

| Faixa | Consumo na faixa | Valor unitário | Subtotal |
|---|---|---|---|
| 0 – 10 m³ | primeiros 10 m³ | R$ 1,00/m³ | R$ 10,00 |
| 11 – 20 m³ | próximos 8 m³ | R$ 2,00/m³ | R$ 16,00 |
| **Total** | **18 m³** | | **R$ 26,00** |

#### Request

```http
POST http://localhost:8080/api/calculos?tabelaId=1
Content-Type: application/json
```

```json
{
  "categoria": "INDUSTRIAL",
  "consumo": 18
}
```

#### Response — `200 OK`

```json
{
  "categoria": "INDUSTRIAL",
  "consumoTotal": 18,
  "valorTotal": 26.00,
  "detalhamento": [
    {
      "faixa": {
        "inicio": 0,
        "fim": 10
      },
      "m3Cobrados": 10,
      "valorUnitario": 1.00,
      "subtotal": 10.00
    },
    {
      "faixa": {
        "inicio": 11,
        "fim": 20
      },
      "m3Cobrados": 8,
      "valorUnitario": 2.00,
      "subtotal": 16.00
    }
  ]
}
```

---

## Guia de Testes com Postman

### Passo 1 — Subir a aplicação

```bash
docker compose up -d
./gradlew bootRun
```

### Passo 2 — Criar uma Tabela Tarifária

No Postman, crie uma nova request:

1. **Method:** `POST`
2. **URL:** `http://localhost:8080/api/tabelas-tarifarias`
3. **Headers:** `Content-Type: application/json`
4. **Body → raw → JSON:**

```json
{
  "nome": "Tabela 2025",
  "dataVigencia": "2025-01-01",
  "categorias": [
    {
      "categoria": "INDUSTRIAL",
      "faixas": [
        { "inicio": 0,  "fim": 10,   "valorUnitario": 1.00 },
        { "inicio": 11, "fim": 20,   "valorUnitario": 2.00 },
        { "inicio": 21, "fim": 30,   "valorUnitario": 3.00 },
        { "inicio": 31, "fim": 9999, "valorUnitario": 5.00 }
      ]
    },
    {
      "categoria": "COMERCIAL",
      "faixas": [
        { "inicio": 0,  "fim": 10,   "valorUnitario": 1.50 },
        { "inicio": 11, "fim": 20,   "valorUnitario": 2.50 },
        { "inicio": 21, "fim": 30,   "valorUnitario": 4.00 },
        { "inicio": 31, "fim": 9999, "valorUnitario": 6.00 }
      ]
    },
    {
      "categoria": "PARTICULAR",
      "faixas": [
        { "inicio": 0,  "fim": 10,   "valorUnitario": 0.80 },
        { "inicio": 11, "fim": 20,   "valorUnitario": 1.50 },
        { "inicio": 21, "fim": 30,   "valorUnitario": 2.50 },
        { "inicio": 31, "fim": 9999, "valorUnitario": 4.00 }
      ]
    },
    {
      "categoria": "PUBLICO",
      "faixas": [
        { "inicio": 0,  "fim": 10,   "valorUnitario": 0.50 },
        { "inicio": 11, "fim": 20,   "valorUnitario": 1.00 },
        { "inicio": 21, "fim": 30,   "valorUnitario": 1.50 },
        { "inicio": 31, "fim": 9999, "valorUnitario": 2.00 }
      ]
    }
  ]
}
```

5. Clique **Send**
6. **Resultado esperado:** Status `201 Created` com o JSON da tabela incluindo o `id` gerado

> **Anote o `id` retornado** (ex: `1`). Ele será usado como `tabelaId` nos próximos endpoints.

### Passo 3 — Listar Tabelas Cadastradas

1. **Method:** `GET`
2. **URL:** `http://localhost:8080/api/tabelas-tarifarias`
3. Clique **Send**
4. **Resultado esperado:** Status `200 OK` com um array contendo todas as tabelas

### Passo 4 — Calcular Valor a Pagar

1. **Method:** `POST`
2. **URL:** `http://localhost:8080/api/calculos?tabelaId=1`
   - Substitua `1` pelo `id` da tabela criada no Passo 2
3. **Headers:** `Content-Type: application/json`
4. **Body → raw → JSON:**

```json
{
  "categoria": "INDUSTRIAL",
  "consumo": 18
}
```

5. Clique **Send**
6. **Resultado esperado:** Status `200 OK` com:
   - `valorTotal`: `26.00`
   - `detalhamento` com **2 faixas** (10 m³ na primeira, 8 m³ na segunda)

#### Outros cenários para testar

| Categoria | Consumo | Resultado esperado |
|---|---|---|
| `INDUSTRIAL` | `5` | 1 faixa, valorTotal = `5.00` |
| `INDUSTRIAL` | `10` | 1 faixa, valorTotal = `10.00` |
| `INDUSTRIAL` | `18` | 2 faixas, valorTotal = `26.00` |
| `INDUSTRIAL` | `25` | 3 faixas, valorTotal = `45.00` |
| `INDUSTRIAL` | `0` | 0 faixas, valorTotal = `0` |
| `COMERCIAL` | `18` | 2 faixas, valorTotal = `35.00` |

### Passo 5 — Excluir Tabela Tarifária

1. **Method:** `DELETE`
2. **URL:** `http://localhost:8080/api/tabelas-tarifarias/1`
   - Substitua `1` pelo `id` da tabela a excluir
3. Clique **Send**
4. **Resultado esperado:** Status `204 No Content`

## Stack Tecnológica

- **Java 21**
- **Spring Boot 4.0.3**
- **Spring Data JPA** — persistência e ORM
- **PostgreSQL 16** — banco de dados relacional
- **Lombok** — redução de boilerplate
- **Gradle** — gerenciamento de build
- **JUnit 5 + Mockito** — testes unitários
