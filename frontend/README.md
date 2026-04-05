# Neexy Bank App

Aplicacao desktop em JavaFX que consome a API do projeto Neexy Bank. Este modulo foi criado para complementar o backend com uma experiencia visual real, permitindo demonstrar o fluxo completo de autenticacao, conta e movimentacoes.

## Stack

- Java 21
- JavaFX
- Java HttpClient
- Jackson
- CSS customizado

## O que o app entrega

- login
- cadastro
- dashboard com KPIs
- consulta de saldo
- deposito
- saque
- transferencia
- extrato com filtros
- modais de feedback
- interface desktop com identidade visual propria

## Como rodar

Com o backend em execucao na porta `8000`:

```powershell
cd frontend
$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd javafx:run
```

## Backend esperado

- API base URL: `http://localhost:8000`
- Swagger: `http://localhost:8000/swagger-ui.html`

## Fluxo recomendado para demonstracao

1. criar uma conta
2. fazer login
3. realizar deposito
4. realizar saque
5. fazer transferencia para outra conta
6. validar dashboard e extrato

## Objetivo no portfolio

Este frontend ajuda a mostrar:

- consumo de API autenticada
- organizacao de telas e componentes
- preocupacao com UX
- capacidade de integrar backend e frontend no mesmo ecossistema Java

## Status

Modulo frontend funcional e pronto para ser apresentado junto com o backend no portfolio.
