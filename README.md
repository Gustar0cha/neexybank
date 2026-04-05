# Neexy Bank

Neexy Bank e um projeto full stack em Java criado para portfolio, simulando a base de um banco digital com foco em regras de negocio, seguranca, arquitetura backend e uma experiencia desktop consumindo API real.

O repositorio esta organizado em formato monorepo com duas aplicacoes:

- `backend/`: API REST em Spring Boot
- `frontend/`: aplicacao desktop em JavaFX

## Por que este projeto e relevante para portfolio

Este projeto foi pensado para demonstrar habilidades valorizadas em vagas de backend Java e empresas do mercado financeiro:

- modelagem de dominio com contexto bancario
- autenticacao e autorizacao com JWT
- operacoes financeiras transacionais
- arquitetura em camadas
- testes unitarios e integracao
- documentacao com Swagger/OpenAPI
- frontend desktop em JavaFX consumindo uma API protegida

## O que o sistema faz

- cadastro de usuario
- login com JWT
- criacao automatica de conta bancaria
- consulta de dados da conta
- consulta de saldo
- deposito
- saque
- transferencia entre contas
- extrato com filtros e paginacao no app desktop
- indicadores visuais no dashboard

## Estrutura do repositorio

```text
neexy-bank/
  .github/
    workflows/
  backend/
  frontend/
  README.md
```

## Stack principal

### Backend

- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Security
- JWT
- PostgreSQL
- Bean Validation
- Swagger / OpenAPI
- JUnit 5
- Mockito
- Testcontainers
- Docker / Docker Compose

### Frontend

- Java 21
- JavaFX
- Java HttpClient
- Jackson
- CSS customizado

## Como rodar localmente

### 1. Backend

Entre em `backend/`, configure Java 21 e as variaveis do banco:

```powershell
cd backend
$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
$env:DB_URL="jdbc:postgresql://localhost:5432/neexy_bank"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="postgres"
.\mvnw.cmd spring-boot:run
```

Documentacao da API:

- Swagger UI: `http://localhost:8000/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8000/v3/api-docs`

### 2. Frontend

Com o backend rodando:

```powershell
cd frontend
$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd javafx:run
```

## Modulos

- [Backend README](./backend/README.md)
- [Frontend README](./frontend/README.md)

## Diferenciais desta versao

- projeto com fluxo ponta a ponta funcionando
- UI desktop personalizada, sem depender apenas de Swagger
- regras de negocio claras para saldo, saque e transferencia
- separacao profissional entre backend e frontend
- estrutura pronta para crescer com novas features

## Proximos passos recomendados

Se quiser evoluir o projeto no futuro sem perder foco de portfolio, os melhores caminhos sao:

- Flyway para versionamento do banco
- refresh token
- auditoria de operacoes
- perfil administrativo
- exportacao de extrato
- empacotamento do app desktop

## Status

Projeto pronto para apresentacao em portfolio e demonstracao tecnica em processos seletivos, especialmente para vagas Java backend e empresas com contexto financeiro ou transacional.
