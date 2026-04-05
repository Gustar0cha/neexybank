# Neexy Bank API

API REST de um mini banco digital desenvolvida com Java 21 e Spring Boot. O objetivo deste modulo e demonstrar uma base backend organizada, com seguranca, regras de negocio e estrutura proxima de um projeto real.

## Visao geral

O backend cobre os principais fluxos de uma conta digital:

- cadastro de usuario
- autenticacao com JWT
- criacao automatica de conta
- consulta de conta e saldo
- deposito
- saque
- transferencia entre contas
- extrato de transacoes
- controle de status da conta

## Stack

- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Security
- JWT
- Spring Validation
- PostgreSQL
- Lombok
- Swagger / OpenAPI
- JUnit 5
- Mockito
- Testcontainers
- Docker e Docker Compose

## Arquitetura

O projeto segue arquitetura em camadas:

- `controller`: exposicao dos endpoints REST
- `service`: regras de negocio
- `repository`: acesso a dados
- `entity`: entidades persistidas
- `dto`: contratos de entrada e saida
- `mapper`: conversao entre entidades e DTOs
- `config`: configuracoes gerais
- `security`: autenticacao e autorizacao
- `exception`: tratamento global e excecoes de dominio
- `documentation`: configuracao OpenAPI
- `util`: utilitarios de apoio

## Regras de negocio implementadas

- email unico por usuario
- senha armazenada com BCrypt
- conta criada automaticamente no cadastro
- saldo nunca fica negativo
- saque exige saldo suficiente
- transferencia exige saldo suficiente
- contas bloqueadas ou encerradas nao podem operar
- transferencias registram entrada e saida
- operacoes financeiras sao transacionais
- endpoints protegidos exigem autenticacao

## Endpoints principais

### Autenticacao

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`

### Conta autenticada

- `GET /api/v1/accounts/me`
- `GET /api/v1/accounts/me/balance`
- `POST /api/v1/accounts/me/deposit`
- `POST /api/v1/accounts/me/withdraw`
- `POST /api/v1/accounts/me/transfer`
- `GET /api/v1/accounts/me/statement?page=0&size=10`

## Como rodar localmente

### Pre-requisitos

- Java 21
- PostgreSQL

### Banco

Crie um banco chamado:

```sql
CREATE DATABASE neexy_bank;
```

### PowerShell

```powershell
$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
$env:DB_URL="jdbc:postgresql://localhost:5432/neexy_bank"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="postgres"
.\mvnw.cmd spring-boot:run
```

API e documentacao:

- API base: `http://localhost:8000`
- Swagger UI: `http://localhost:8000/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8000/v3/api-docs`

## Como rodar com Docker

```powershell
docker compose up --build
```

Servicos esperados:

- API: `http://localhost:8000`
- PostgreSQL: `localhost:5432`

## Testes

```powershell
.\mvnw.cmd test
```

Observacoes:

- testes unitarios usam Mockito
- teste de integracao usa Testcontainers com PostgreSQL
- se Docker nao estiver disponivel, o teste de integracao pode ser ignorado

## Exemplos rapidos

### Registro

```json
{
  "fullName": "Gustavo Rocha",
  "email": "gustavo@example.com",
  "password": "Senha123"
}
```

### Login

```json
{
  "email": "gustavo@example.com",
  "password": "Senha123"
}
```

### Deposito

```json
{
  "amount": 150.00,
  "description": "Deposito inicial"
}
```

### Transferencia

```json
{
  "destinationAccountNumber": "87654321",
  "amount": 25.00,
  "description": "Pix amigo"
}
```

## Pipeline

O repositorio possui CI em GitHub Actions:

- [CI workflow](../.github/workflows/ci.yml)

## Melhorias futuras

- Flyway
- refresh token
- rate limiting
- observabilidade
- auditoria detalhada
- limites diarios de operacao

## Status

Modulo backend funcional, organizado e pronto para demonstracao tecnica em portfolio.
