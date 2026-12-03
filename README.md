# 💸 Transferências API

> 🚧👷‍♂️ **PROJETO EM CONSTRUÇÃO** 👷‍♀️🚧
>
> 🏗️ Essa API está sendo construída aos poucos, como laboratório de estudos. Tem coisa pronta, tem coisa pela metade e tem coisa que ainda é só ideia. Pode quebrar, pode mudar, pode explodir 💥 — use com carinho! 🦆

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791?logo=postgresql)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-3.9-231F20?logo=apachekafka)
![Redis](https://img.shields.io/badge/Redis-7-DC382D?logo=redis)
![AWS S3](https://img.shields.io/badge/AWS-S3-569A31?logo=amazons3)
![Status](https://img.shields.io/badge/status-em%20constru%C3%A7%C3%A3o-yellow)

API REST para **registro e consulta de transferências** entre contas, com autenticação JWT, publicação de eventos no Kafka, cache com Redis, upload de comprovantes para o Amazon S3 e métricas expostas para Prometheus/Grafana.

---

## 📑 Sumário

- [O que a aplicação faz](#-o-que-a-aplicação-faz)
- [Arquitetura](#-arquitetura)
- [Stack](#-stack)
- [Estrutura do projeto](#-estrutura-do-projeto)
- [Pré-requisitos](#-pré-requisitos)
- [Como executar](#-como-executar)
- [Endpoints](#-endpoints)
- [Observabilidade](#-observabilidade)
- [Testes](#-testes)
- [Próximos passos](#-próximos-passos-roadmap)
- [Como contribuir](#-como-contribuir)

---

## ✨ O que a aplicação faz

| Funcionalidade | Status |
|---|---|
| 🔐 Login com usuário/senha e emissão de **JWT (HS256, 15 min)** | ✅ Pronto (usuário em memória) |
| ➕ Criar transferência entre conta de origem e destino | ✅ Pronto |
| 🔎 Consultar transferência por ID, com **cache no Redis (TTL 10 min)** | ✅ Pronto |
| 📨 Publicar evento `transferencias.criadas` no **Kafka** (3 partições, chave = conta de origem) | ✅ Pronto |
| 👂 Consumidores Kafka de **notificação** e **auditoria** (grupos distintos) | 🚧 Apenas logam o evento |
| 📎 Anexar comprovante (até 5 MB) e enviar para o **bucket S3** | ✅ Pronto |
| 📊 Métricas customizadas no **Prometheus** (transferências, valores, uploads) | ✅ Pronto |
| 🧾 Respostas de erro padronizadas em **RFC 7807 (`ProblemDetail`)** | ✅ Pronto |
| 💰 Regras de negócio (saldo, limites, contas válidas…) | ❌ Ainda não |
| 📧 Envio de e-mail de notificação | ❌ Ainda não |

---

## 🏛️ Arquitetura

```
                ┌──────────────┐
  Cliente ────▶ │  /auth/login │ ──▶ JWT
                └──────────────┘
                       │  Bearer token
                       ▼
                ┌─────────────────────────┐     ┌────────────┐
                │ TransferenciaController │ ──▶ │ PostgreSQL │
                └──────────┬──────────────┘     └────────────┘
                           │                     ┌────────────┐
                           ├── cache ──────────▶ │   Redis    │
                           │                     └────────────┘
                           │                     ┌────────────┐
                           ├── comprovante ───▶  │   AWS S3   │
                           │                     └────────────┘
                           ▼
                ┌─────────────────────────┐
                │ Kafka: transferencias.  │
                │ criadas (3 partições)   │
                └──────┬───────────┬──────┘
                       ▼           ▼
                 [notificacao] [auditoria]   ← consumer groups

   Actuator /actuator/prometheus ──▶ Prometheus ──▶ Grafana
```

---

## 🧰 Stack

- **Java 21** (com `--enable-preview` — usamos *String Templates*)
- **Spring Boot 4.2** — Web MVC, Data JPA, Validation, Security, OAuth2 Resource Server, Kafka, Cache, Data Redis, Actuator
- **PostgreSQL 16** — persistência
- **Apache Kafka 3.9** (modo KRaft) + **Kafka UI**
- **Redis 7** — cache
- **AWS SDK v2 (S3)** — armazenamento de comprovantes
- **Micrometer + Prometheus + Grafana** — observabilidade
- **Docker Compose** — infraestrutura local

---

## 🗂️ Estrutura do projeto

```
src/main/java/com/quack_tech/transferencias_api
├── controller/          # AuthController, TransferenciaController
├── domain/              # Entidade Transferencia
├── dto/                 # Requests/Responses (records)
│   └── events/          # TransferenciaEnviadaEvent (payload Kafka)
├── infra/
│   ├── config/          # Kafka (tópico) e S3
│   ├── exceptions/      # Exceções de domínio
│   ├── security/        # SecurityConfig (JWT, usuários)
│   └── GlobalExceptionHandler.java
├── repository/          # Spring Data JPA
└── service/             # Regras, publicação/consumo Kafka, upload S3, métricas
infra/
├── docker-compose.yml   # Postgres, Redis, Kafka, Kafka UI, Prometheus, Grafana
└── prometheus.yml
```

---

## 📋 Pré-requisitos

- ☕ JDK 21
- 🐳 Docker e Docker Compose
- ☁️ Credenciais AWS com permissão de `s3:PutObject` em um bucket (necessário só para o upload de comprovantes)

---

## 🚀 Como executar

### 1. Clonar o repositório

```bash
git clone git@github.com:joaoalbuquerq/transferencias-api.git
cd transferencias-api
```

### 2. Subir a infraestrutura

```bash
docker compose -f infra/docker-compose.yml up -d
```

| Serviço | Endereço |
|---|---|
| PostgreSQL | `localhost:5432` (db `transferencias`, user/senha `app`) |
| Redis | `localhost:6379` |
| Kafka | `localhost:9092` |
| Kafka UI | http://localhost:8090 |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 (admin/admin) |

### 3. Configurar variáveis de ambiente

```bash
# Obrigatória — chave HMAC do JWT (mínimo 32 caracteres / 256 bits)
export JWT_SECRET="uma-chave-bem-grande-e-secreta-com-32+-chars"

# Opcional — nome do bucket (padrão: transferencias-lab-comprovante)
export S3_BUCKET="meu-bucket"

# Credenciais AWS (lidas pela cadeia padrão do SDK; região fixa us-east-1)
export AWS_ACCESS_KEY_ID="..."
export AWS_SECRET_ACCESS_KEY="..."
```

### 4. Rodar a aplicação

```bash
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="--enable-preview"
```

Ou gerando o jar:

```bash
./mvnw clean package -DskipTests
java --enable-preview -jar target/transferencias-api-0.0.1-SNAPSHOT.jar
```

A API sobe em **http://localhost:8080** 🎉

---

## 🔌 Endpoints

> Todos os endpoints (exceto login e actuator) exigem o header `Authorization: Bearer <token>`.

### 🔐 Login

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login": "joao", "senha": "123456"}'
```

```json
{ "token": "eyJhbGciOiJIUzI1NiJ9..." }
```

> ⚠️ Usuário de teste em memória — só para desenvolvimento!

### ➕ Criar transferência — `POST /transferencias`

```bash
curl -X POST http://localhost:8080/transferencias \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"contaOrigem": "12345-6", "contaDestino": "65432-1", "valor": 150.75}'
```

**201 Created** (com header `Location`):

```json
{
  "id": "6f1c2a3e-...",
  "contaOrigem": "12345-6",
  "contaDestino": "65432-1",
  "valor": 150.75,
  "criadaEm": "2026-12-03T12:00:00Z",
  "temComprovante": false
}
```

### 🔎 Buscar transferência — `GET /transferencias/{id}`

```bash
curl http://localhost:8080/transferencias/{id} -H "Authorization: Bearer $TOKEN"
```

Respostas: **200 OK** ou **404 Not Found** (`ProblemDetail`).

### 📎 Anexar comprovante — `POST /transferencias/{id}/comprovante`

```bash
curl -X POST http://localhost:8080/transferencias/{id}/comprovante \
  -H "Authorization: Bearer $TOKEN" \
  -F "arquivo=@comprovante.pdf"
```

Resposta: **204 No Content**. O arquivo vai para `s3://<bucket>/comprovantes/{id}/{uuid}-{nome}`.

### ❗ Erros

Validação retorna **422 Unprocessable Content**:

```json
{
  "status": 422,
  "detail": "Erro de validação",
  "erros": { "valor": "O valor da transferência deve ser positivo" }
}
```

---

## 📊 Observabilidade

Endpoints públicos do Actuator:

- `GET /actuator/health`
- `GET /actuator/prometheus`

Métricas customizadas:

| Métrica | Tipo | Descrição |
|---|---|---|
| `transferencias_criadas_total` | Counter | Total de transferências criadas |
| `transferencias_valor_reais` | DistributionSummary | Distribuição dos valores transferidos |
| `comprovantes_enviados_total` | Counter | Comprovantes enviados ao S3 |
| `comprovantes_upload_duracao_seconds` | Timer (histograma) | Tempo de upload ao S3 (permite p95/p99) — 🚧 registrado, mas ainda não medido |

No Grafana, adicione o Prometheus como data source usando a URL `http://prometheus:9090`.

---

## 🧪 Testes

```bash
./mvnw test
```

> 🚧 A cobertura de testes ainda é mínima (só o teste de contexto). Está no roadmap!

---

## 🗺️ Próximos passos (roadmap)

### 💰 Regras de negócio mais sólidas
- [ ] Entidade **Conta** com saldo, titular e status (ativa/bloqueada)
- [ ] Validar existência das contas de origem e destino
- [ ] Impedir transferência para a **mesma conta**
- [ ] Verificar **saldo suficiente** e debitar/creditar de forma atômica
- [ ] **Limites** diários e por operação
- [ ] **Idempotência** (header `Idempotency-Key`) para evitar transferências duplicadas
- [ ] **Concorrência**: lock otimista/pessimista no saldo
- [ ] Ciclo de **status** da transferência (`PENDENTE → CONCLUIDA / FALHOU / ESTORNADA`)
- [ ] Validar tipo do comprovante (PDF/imagem) e não permitir sobrescrever

### 📧 Serviço de e-mail e notificações
- [ ] Consumidor `notificacao` enviando **e-mail** real (Spring Mail / Amazon SES)
- [ ] Templates de e-mail (Thymeleaf) para transferência enviada e recebida
- [ ] **Retry + Dead Letter Topic** para falhas de envio
- [ ] Persistir trilha de **auditoria** em vez de só logar

### 🔐 Segurança
- [ ] Usuários persistidos no banco (sair do `InMemoryUserDetailsManager`)
- [ ] Refresh token
- [ ] Vincular transferência ao usuário autenticado e restringir acesso por dono
- [ ] Rate limiting

### ☁️ Infra e qualidade
- [ ] Endpoint para baixar comprovante via **URL pré-assinada** (o `S3Presigner` já está configurado 👀)
- [ ] **Outbox pattern** para garantir consistência entre banco e Kafka
- [ ] Migrações com **Flyway** (sair do `ddl-auto=update`)
- [ ] Testes unitários e de integração com **Testcontainers** (Postgres, Kafka, Redis, LocalStack)
- [ ] **LocalStack** no compose para S3 local
- [ ] Documentação **OpenAPI/Swagger**
- [ ] Dockerfile da aplicação + pipeline de **CI/CD** (GitHub Actions)
- [ ] Dashboards do Grafana versionados no repositório
- [ ] Medir de fato o tempo de upload no timer `comprovantes.upload.duracao`
- [ ] Paginação e filtros na listagem de transferências

---

## 🤝 Como contribuir

Contribuições são muito bem-vindas! 🦆💛

1. Faça um **fork** do projeto
2. Crie uma branch a partir da `main`:
   ```bash
   git checkout -b feat/minha-feature
   ```
3. Faça suas alterações e garanta que o build passa:
   ```bash
   ./mvnw clean verify
   ```
4. Faça commits pequenos e descritivos (sugestão: [Conventional Commits](https://www.conventionalcommits.org/pt-br/)):
   ```
   feat: adiciona validação de saldo
   fix: corrige evicção do cache ao anexar comprovante
   docs: atualiza README
   ```
5. Envie para o seu fork e abra um **Pull Request** descrevendo o que mudou e por quê

### 📏 Boas práticas
- Siga a organização de pacotes existente (`controller`, `service`, `domain`, `dto`, `infra`)
- Use `record` para DTOs e eventos
- Erros devem ser tratados no `GlobalExceptionHandler` retornando `ProblemDetail`
- **Nunca** commite segredos (JWT secret, credenciais AWS) — use variáveis de ambiente
- Escreva testes para novas regras de negócio
- Pegou um item do roadmap? Abra uma *issue* antes para alinhar 😉

---

<p align="center">
  🚧 Feito com ☕, 🦆 e muita vontade de aprender — <b>ainda em obras!</b> 🚧
</p>
