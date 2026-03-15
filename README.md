# getting-coin-api

Projeto de estudos desenvolvido para praticar construção de APIs REST com Java e Spring Boot,
consumo de banco de dados PostgreSQL via Spring Data JPA e organização de código por
package-by-feature.

Esta API consome os dados produzidos pelo pipeline de extração disponível no repositório
[pipeline-gettingcoin](https://github.com/alvaromashni/pipeline-gettingcoin), que realiza
a coleta diária de cotações de moedas (USD, EUR, BRL, GBP) e os armazena em um banco
PostgreSQL. A API lê esses dados e os expõe com cálculos de análise via endpoints REST.

---

## Repositórios do projeto

| Repositório | Descrição |
|-------------|-----------|
| [pipeline-gettingcoin](https://github.com/alvaromashni/pipeline-gettingcoin) | Pipeline ELT — extração, carga e orquestração com Airflow |
| [getting-coin-api](https://github.com/alvaromashni/getting-coin-api) | API REST — análise e exposição dos dados via Spring Boot |

---

## Pré-requisitos

Para que esta API funcione corretamente, o pipeline do repositório
[pipeline-gettingcoin](https://github.com/alvaromashni/pipeline-gettingcoin) precisa estar
em execução e ter populado a tabela `raw.exchange_rates` no banco PostgreSQL.

Siga as instruções de configuração do pipeline antes de executar esta API.

---

## Tecnologias utilizadas

- Java 17
- Spring Boot 3.2
- Spring Data JPA — acesso ao banco de dados
- Spring Validation — validação de parâmetros
- PostgreSQL 16 — banco de dados compartilhado com o pipeline
- Lombok — redução de código repetitivo
- Maven — gerenciamento de dependências

---

## Arquitetura

```
[Cliente HTTP]
       |
  [Controller]      recebe a requisição e valida os parâmetros
       |
  [Service]         aplica a lógica de negócio e cálculos
       |
  [Repository]      consulta o PostgreSQL via Spring Data JPA
       |
  [PostgreSQL]      banco alimentado pelo pipeline-gettingcoin
```

---

## Estrutura do projeto

Organizado por package-by-feature — cada funcionalidade agrupa todos os seus arquivos
(entity, repository, service, controller e DTOs) em um único pacote.

```
src/main/java/com/exchangerate/
|
|-- ExchangeRateApplication.java
|
|-- rates/
    |-- ExchangeRate.java               # entity — mapeia raw.exchange_rates
    |-- ExchangeRateRepository.java     # repository — consultas JPA
    |-- ExchangeRateService.java        # service — lógica e cálculos
    |-- ExchangeRateController.java     # controller — endpoints REST
    |-- ExchangeRateExceptionHandler.java  # tratamento centralizado de erros
    |-- dto/
        |-- LatestRateDTO.java
        |-- SummaryDTO.java
        |-- ComparisonDTO.java
        |-- DailyVariationDTO.java
```

---

## Configuração

### Variáveis do `application.properties`

```properties
spring.datasource.url=jdbc:postgresql://localhost:55433/datalake
spring.datasource.username=postgres
spring.datasource.password=sua_senha

spring.jpa.hibernate.ddl-auto=none
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.default_schema=raw
spring.jpa.properties.hibernate.format_sql=true

server.port=8081
server.servlet.context-path=/api

spring.jackson.date-format=yyyy-MM-dd
spring.jackson.serialization.write-dates-as-timestamps=false
```

Observação: `ddl-auto=none` garante que o JPA nunca altere a estrutura do banco,
que é de responsabilidade exclusiva do pipeline.

---

## Como executar

```bash
mvn spring-boot:run
```

A API estará disponível em `http://localhost:8081/api`.

---

## Endpoints

### GET /api/rates/latest

Retorna a cotação mais recente de cada moeda em relação ao dólar (USD).

```bash
curl http://localhost:8081/api/rates/latest
```

```json
[
  { "currency": "BRL", "rate": 5.843200, "date": "2026-03-14" },
  { "currency": "EUR", "rate": 0.921400, "date": "2026-03-14" },
  { "currency": "GBP", "rate": 0.784600, "date": "2026-03-14" }
]
```

---

### GET /api/rates/summary?currency={moeda}

Retorna média, mínima e máxima dos últimos 7 dias para a moeda informada.

```bash
curl http://localhost:8081/api/rates/summary?currency=BRL
```

```json
{
  "currency": "BRL",
  "average": 5.821300,
  "min": 5.780000,
  "max": 5.870000,
  "periodStart": "2026-03-07",
  "periodEnd": "2026-03-14"
}
```

---

### GET /api/rates/compare?from={moeda}&to={moeda}

Retorna as cotações das duas moedas lado a lado, dia a dia, no período de 7 dias.

```bash
curl "http://localhost:8081/api/rates/compare?from=EUR&to=BRL"
```

```json
[
  {
    "date": "2026-03-08",
    "fromCurrency": "EUR",
    "fromRate": 0.919800,
    "toCurrency": "BRL",
    "toRate": 5.810000
  }
]
```

---

### GET /api/rates/variation?currency={moeda}

Retorna a variação percentual dia a dia da moeda informada.

```bash
curl http://localhost:8081/api/rates/variation?currency=EUR
```

```json
[
  {
    "date": "2026-03-09",
    "currency": "EUR",
    "rate": 0.921400,
    "variationPercent": 0.1742
  }
]
```

---

## Tratamento de erros

Erros são retornados em formato consistente:

```json
{
  "status": 400,
  "error": "Parâmetro obrigatório ausente: currency",
  "timestamp": "2026-03-14T16:00:00"
}
```

| Código | Situação |
|--------|----------|
| 400 | Parâmetro obrigatório ausente na requisição |
| 404 | Nenhum dado encontrado para a moeda informada |

---

## Conceitos praticados

- API REST com Spring Boot
- Acesso a banco de dados com Spring Data JPA
- Organização de código por package-by-feature
- Uso de `record` do Java 17 para DTOs imutáveis
- Injeção de dependência por construtor com Lombok
- Tratamento centralizado de erros com `@RestControllerAdvice`
- Cálculos sobre séries temporais (variação percentual, médias, mínimos e máximos)
- Integração com banco de dados alimentado por pipeline externo

---

## Observações

Este é um projeto de estudos. O objetivo é praticar o desenvolvimento de uma API REST
que consome dados produzidos por um pipeline de engenharia de dados, simulando uma
arquitetura real de separação de responsabilidades entre ingestão e exposição de dados.
Não é indicado para uso em produção sem revisão de segurança, tratamento de erros
robusto e testes adequados.
