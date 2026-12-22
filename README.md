# Triagem de Currículos para RH

[![CI](https://github.com/Joloano/Triagem-de-Curriculos-Para-RH/actions/workflows/ci.yml/badge.svg)](https://github.com/Joloano/Triagem-de-Curriculos-Para-RH/actions/workflows/ci.yml)

API REST para o RH cadastrar vagas e candidatos, receber candidaturas e priorizar os currículos com uma pontuação automática e explicada.

**Tecnologias:** Java 17, Spring Boot 3.3, Spring Security, PostgreSQL 17, Flyway, Swagger, Docker e GitHub Actions.

## O que ela faz

- Cadastro de **vagas** com filtros, encerramento e prazo de inscrição
- Cadastro de **candidatos** com validação de CPF
- **Candidaturas** com etapas controladas, da inscrição à aprovação
- **Triagem por regras**, com pontuação de 0 a 100 e parecer explicando cada critério
- **Ranking** dos candidatos de cada vaga

## Como rodar

Você precisa do [Docker](https://www.docker.com/).

1. Copie `.env.example` para `.env` e defina `TRIAGEM_SENHA`. Sem ela, a API não sobe.
2. Para já começar com dados fictícios, defina também `SPRING_PROFILES_ACTIVE=demo`.
3. Suba tudo:

```bash
docker compose up --build
```

Abra <http://localhost:8080/swagger-ui.html>, clique em **Authorize** e entre com o usuário `rh` e a senha que você definiu.

> Se você já tinha um container do projeto usando a porta 5435, pare-o antes com `docker stop triagem-db`.

### Desenvolvimento, com Java 17

Suba só o banco e rode a aplicação pelo Maven:

```bash
docker compose up -d db
TRIAGEM_SENHA=sua-senha ./mvnw spring-boot:run
```

No PowerShell:

```powershell
$env:TRIAGEM_SENHA = "sua-senha"
.\mvnw.cmd spring-boot:run
```

### Configuração

| Variável | Padrão | Uso |
|---|---|---|
| `TRIAGEM_SENHA` | nenhum (obrigatória) | Senha do RH |
| `TRIAGEM_USUARIO` | `rh` | Usuário do RH |
| `DB_URL` | `jdbc:postgresql://localhost:5435/triagem` | Endereço do banco |
| `DB_USUARIO` e `DB_SENHA` | `postgres` | Acesso ao banco |
| `PORT` | `8080` | Porta da API |
| `MOSTRAR_SQL` | `false` | Mostra o SQL no console |

## Endpoints

Todas as rotas `/api` exigem login (HTTP Basic). Os detalhes de cada uma estão no Swagger.

| Método | Rota | O que faz |
|---|---|---|
| `POST` `GET` | `/api/vagas` | Cadastra e lista (filtros: `area`, `nivel`, `aberta`) |
| `GET` `PUT` `DELETE` | `/api/vagas/{id}` | Consulta, atualiza e exclui |
| `PATCH` | `/api/vagas/{id}/encerrar` e `/reabrir` | Fecha ou reabre as inscrições |
| `POST` | `/api/vagas/{id}/triagem` | Tria todas as candidaturas recebidas |
| `GET` | `/api/vagas/{id}/ranking` | Candidatos triados, do maior para o menor |
| `POST` `GET` | `/api/candidatos` | Cadastra e lista |
| `GET` `PUT` `DELETE` | `/api/candidatos/{id}` | Consulta, atualiza e exclui |
| `POST` `GET` | `/api/candidaturas` | Inscreve e lista (filtros: `vagaId`, `candidatoId`, `etapa`) |
| `GET` | `/api/candidaturas/{id}` | Consulta |
| `PATCH` | `/api/candidaturas/{id}/etapa` | Muda a etapa |
| `POST` | `/api/candidaturas/{id}/triagem` | Tria uma candidatura |

As listas aceitam `page`, `size` (até 100) e `sort`. Os erros seguem o formato `ProblemDetail`: `400` para dados inválidos, `401` sem login, `404` para registro inexistente e `409` para regra de negócio.

## Como funciona a triagem

| Critério | Peso | Regra |
|---|---|---|
| Experiência | 40 | Proporcional aos anos mínimos da vaga |
| Escolaridade | 30 | Total se atende, metade se está um nível abaixo |
| Pretensão salarial | 30 | Total até o salário da vaga, caindo a zero em 50% acima |

- A triagem **só recomenda**. Aprovar ou reprovar é sempre decisão de uma pessoa.
- Nome, idade, CPF e contato **não chegam ao avaliador**.
- São regras fixas, não inteligência artificial. O texto do resumo ainda não é analisado: isso está na [issue #16](https://github.com/Joloano/Triagem-de-Curriculos-Para-RH/issues/16).

### Etapas

```mermaid
stateDiagram-v2
    [*] --> RECEBIDA
    RECEBIDA --> EM_ANALISE
    EM_ANALISE --> ENTREVISTA
    ENTREVISTA --> APROVADA
    RECEBIDA --> REPROVADA
    EM_ANALISE --> REPROVADA
    ENTREVISTA --> REPROVADA
    APROVADA --> [*]
    REPROVADA --> [*]
```

## Organização do código

| Pacote | Responsabilidade |
|---|---|
| `controller` | Rotas da API |
| `service` | Regras de negócio e transações |
| `triagem` | Cálculo da pontuação |
| `repository` | Acesso ao banco |
| `model` e `enums` | Entidades e valores do domínio |
| `dto` | Entrada e saída da API |
| `exception` | Conversão dos erros em respostas |
| `config` | Segurança e fuso horário |

O banco é criado pelas migrations em `src/main/resources/db/migration`. O diagrama de classes está em [`docs/classes-triagem.drawio`](docs/classes-triagem.drawio) e abre no [draw.io](https://app.diagrams.net).

## Testes

Os testes usam um PostgreSQL de verdade, em um schema separado (`testes`), sem tocar nos dados da aplicação:

```bash
docker compose up -d db
./mvnw verify
```

O CI roda os testes e também sobe tudo com Docker, percorrendo o fluxo completo com [`scripts/teste-fluxo.sh`](scripts/teste-fluxo.sh).

## Limitações

- Há um único usuário, com acesso total
- O login é HTTP Basic: em produção, use HTTPS na frente da API
