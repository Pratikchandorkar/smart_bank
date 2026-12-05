# SmartBank

**A backend-only banking operations platform for complaint management, customer sentiment analysis, simulated transaction risk scoring, and fraud-alert review.**

SmartBank is a portfolio project built with Java 21 and Spring Boot 4. It demonstrates a modular REST API, JWT-based authentication, role-based authorization, relational and document persistence, Redis-backed operational features, and reliable event publication through a transactional outbox.

> **Project scope:** This application uses simulated banking transactions. It is not connected to a real bank, payment network, core banking platform, or production fraud feed. Its fraud and sentiment engines are deterministic rule-based implementations, not machine-learning models. Do not use it to make real financial, credit, or fraud decisions.

---

## Contents

- [What the application does](#what-the-application-does)
- [Features](#features)
- [Architecture](#architecture)
- [Technology stack](#technology-stack)
- [Application modules](#application-modules)
- [Roles and permissions](#roles-and-permissions)
- [REST API reference](#rest-api-reference)
- [Data model and persistence](#data-model-and-persistence)
- [Event-driven processing](#event-driven-processing)
- [Fraud risk scoring](#fraud-risk-scoring)
- [Sentiment analysis](#sentiment-analysis)
- [Configuration](#configuration)
- [Run with Docker Compose](#run-with-docker-compose)
- [Run locally without containerizing the application](#run-locally-without-containerizing-the-application)
- [Build and test](#build-and-test)
- [Example API workflow](#example-api-workflow)
- [Observability and API documentation](#observability-and-api-documentation)
- [Project structure](#project-structure)
- [Known limitations and production considerations](#known-limitations-and-production-considerations)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [License](#license)

---

## What the application does

Banks need to resolve customer complaints efficiently while identifying potentially suspicious transaction patterns and understanding customer dissatisfaction. SmartBank brings these operational concerns into one backend application.

A customer can register, authenticate, submit a complaint, add messages to its conversation, and simulate transactions. The application assigns complaint priority, performs local sentiment analysis on complaint text, evaluates simulated transactions against configurable risk rules, and creates fraud alerts when a configured threshold is reached. Support staff, fraud analysts, managers, and administrators receive different levels of access.

The application also records important business events in PostgreSQL before publishing them asynchronously to Kafka. Redis supports transaction-velocity tracking and cached analytics. MongoDB stores complaint conversations and sentiment-analysis documents.

## Features

### Authentication and authorization

- Customer registration and login.
- Password hashing with BCrypt.
- JWT bearer-token authentication.
- Stateless Spring Security configuration.
- Role-based access control for customers, support agents, fraud analysts, managers, and administrators.
- Customer self-registration always assigns the `CUSTOMER` role. Privileged roles must be provisioned through a controlled administrative process; the public registration endpoint does not accept a role.

### Complaint management

- Create complaints with a category, subject, and description.
- Generate a complaint reference number.
- Assign an initial priority based on complaint category.
- Calculate an SLA deadline using the configured default SLA duration.
- View a customer's own complaints.
- View complaints assigned to a support agent.
- Allow managers and administrators to view and assign complaints.
- Update complaint status with application-level transition checks.
- Store complaint conversation messages in MongoDB.
- Run sentiment analysis when a complaint is created.
- Publish a complaint-created event through the outbox.

### Local sentiment analysis

- Dictionary-based banking sentiment classification.
- Positive, negative, and neutral sentiment labels.
- Low, medium, high, and critical sentiment levels.
- Weighted positive and negative terms.
- Basic negation handling over the preceding three tokens.
- Basic intensifier handling for the immediately preceding token.
- Urgency keyword detection.
- Detected keyword lists and an explanatory result.
- MongoDB persistence for complaint-triggered sentiment analysis.
- Aggregate sentiment statistics for authorized staff.

### Simulated transaction and fraud detection

- Customer-submitted simulated transactions.
- Configurable transaction amount thresholds.
- New-beneficiary risk indicator.
- Redis-backed transaction-velocity indicator.
- Risk score from 0 to 100.
- Risk levels: `LOW`, `MEDIUM`, `HIGH`, and `CRITICAL`.
- Automatic fraud-alert creation when the configured alert threshold is reached.
- Fraud-alert review workflow for fraud analysts, managers, and administrators.
- Customer-only transaction history access.

### Event-driven integration

- PostgreSQL transactional outbox.
- Scheduled outbox batch claiming.
- Kafka event publication.
- Retry handling with configurable retry limits and backoff bounds.
- Published-event retention cleanup.

The outbox publisher is implemented in this repository. Kafka consumer/listener workflows and consumer-side deduplication are not currently implemented.

### Analytics, caching, and operations

- Operational dashboard metrics for complaints, transactions, fraud alerts, and sentiment analysis.
- Redis-backed analytics caching.
- Spring Boot Actuator health and metrics endpoints.
- Correlation ID filter that accepts a safe incoming `X-Correlation-ID` or generates one.
- Structured application logging configuration.
- OpenAPI / Swagger UI integration.
- Flyway-managed PostgreSQL schema migrations.

---

## Architecture

```mermaid
flowchart TB
    Client[REST API Client]
    Security[Spring Security + JWT]
    API[Spring Boot REST Controllers]

    subgraph Modules[Application Modules]
      Auth[Authentication]
      Complaint[Complaint Management]
      Sentiment[Local Sentiment Analysis]
      Fraud[Transaction Simulation + Fraud Scoring]
      Analytics[Operational Analytics]
      Outbox[Transactional Outbox]
    end

    subgraph Storage[Persistence and Infrastructure]
      PG[(PostgreSQL)]
      Mongo[(MongoDB)]
      Redis[(Redis)]
      Kafka[(Apache Kafka)]
    end

    Client --> Security --> API
    API --> Auth
    API --> Complaint
    API --> Sentiment
    API --> Fraud
    API --> Analytics
    Complaint --> PG
    Complaint --> Mongo
    Complaint --> Sentiment
    Fraud --> PG
    Fraud --> Redis
    Analytics --> PG
    Analytics --> Mongo
    Analytics --> Redis
    Complaint --> Outbox
    Fraud --> Outbox
    Outbox --> PG
    Outbox --> Kafka
```

### Architectural boundaries

| Component | Responsibility |
|---|---|
| REST controllers | HTTP routing, request validation, authentication context, and response mapping |
| Services | Business rules and orchestration |
| Repositories | PostgreSQL/JPA and MongoDB data access |
| PostgreSQL | Users, roles, complaints, assignments, transactions, fraud alerts, and outbox records |
| MongoDB | Complaint conversation documents and sentiment-analysis documents |
| Redis | Transaction-velocity counters and analytics cache |
| Kafka | Asynchronous publication target for recorded business events |
| Flyway | Versioned relational database schema changes |

The application is a modular monolith. Modules are separated by package and responsibility, but they are deployed as one Spring Boot service.

## Technology stack

| Technology | Usage |
|---|---|
| Java 21 | Application runtime and language level |
| Spring Boot 4.0.0 | Application framework |
| Spring Web MVC | REST endpoints |
| Spring Security | Authentication and authorization |
| JSON Web Token (JJWT) | Access-token generation and validation |
| Spring Data JPA / Hibernate | Relational persistence |
| PostgreSQL 17 (Compose) | Primary relational database |
| Flyway | SQL schema migrations |
| Spring Data MongoDB | Document persistence |
| MongoDB 8 (Compose) | Complaint conversations and sentiment documents |
| Spring Data Redis | Redis access |
| Redis 8 (Compose) | Velocity counters and cache storage |
| Spring Kafka | Kafka producer integration |
| Apache Kafka 4.1 (Compose) | Event broker |
| Spring Cache | Analytics cache abstraction |
| Spring Boot Actuator | Health and metrics endpoints |
| Springdoc OpenAPI 3.0.0 | API documentation UI |
| Lombok | Boilerplate reduction |
| Maven | Build and dependency management |
| JUnit 5 / Spring Boot Test | Automated tests |
| Docker / Docker Compose | Local infrastructure and application deployment |

---

## Application modules

### 1. Authentication (`auth`)

The authentication module manages user registration, login, password encoding, JWT issuance, and the current-user endpoint. Roles are seeded by the first Flyway migration.

Available role names:

- `CUSTOMER`
- `SUPPORT_AGENT`
- `FRAUD_ANALYST`
- `MANAGER`
- `ADMIN`

Public registration creates a customer account. It does not provide a public mechanism for assigning staff or administrator roles.

### 2. Complaint management (`complaint`)

A complaint is stored in PostgreSQL with its customer, optional assigned support agent, category, priority, status, subject, description, SLA deadline, and timestamps. Assignment history is stored separately in PostgreSQL. Conversation comments are stored as MongoDB documents.

Complaint categories:

`TRANSACTION_FAILURE`, `UNAUTHORIZED_TRANSACTION`, `ACCOUNT_ACCESS`, `CARD_ISSUE`, `LOAN_ISSUE`, `CHARGES_AND_FEES`, `ACCOUNT_STATEMENT`, `CUSTOMER_SERVICE`, `OTHER`.

Complaint priorities:

`LOW`, `MEDIUM`, `HIGH`, `CRITICAL`.

Complaint statuses:

`OPEN`, `ASSIGNED`, `IN_PROGRESS`, `ESCALATED`, `RESOLVED`, `CLOSED`.

The initial priority is determined from the complaint category by the complaint service. It is not currently a configurable machine-learning prediction. The service calculates an SLA deadline, but this source tree does not currently contain an automatic SLA-escalation scheduler.

### 3. Sentiment analysis (`sentiment`)

The sentiment service uses a local banking vocabulary and deterministic scoring rules. It does not call an external AI service or transmit complaint text to a third-party sentiment provider.

For complaints, the service analyzes the subject and description after the complaint is saved. The resulting analysis document is stored in MongoDB. The standalone analyze endpoint returns a result but does not itself persist an analysis document.

### 4. Fraud detection (`fraud`)

Customers submit simulated transaction details. The service increments a Redis velocity counter, calculates a risk score, persists the transaction, records an outbox event, and creates a fraud alert when the score reaches the configured threshold.

This is a rules engine for demonstration and testing. It does not block transactions, connect to a real payment rail, or establish that fraud has occurred.

### 5. Event outbox (`events`)

Business services record outbox rows in the same PostgreSQL transaction as the related business operation. A scheduled publisher claims eligible rows and sends their payload to Kafka. Failed sends are retried according to the configured policy.

The delivery model is at-least-once. A message may be published more than once in failure/retry scenarios. Any future consumer must be idempotent and deduplicate events using a stable event identifier.

### 6. Analytics (`analytics`)

The operational dashboard aggregates counts from PostgreSQL and MongoDB and caches the response in Redis. The response includes complaint status counts, transaction counts, suspicious transaction counts, fraud-alert counts, and sentiment-analysis counts.

The source databases do not share a distributed read transaction. Dashboard values are therefore an operational snapshot, not a perfectly synchronized cross-database view.

### 7. Common infrastructure (`common`, `config`)

Shared infrastructure includes API error responses, exception handling, correlation IDs, cache configuration, scheduling, and OpenAPI configuration.

---

## Roles and permissions

| Capability | CUSTOMER | SUPPORT_AGENT | FRAUD_ANALYST | MANAGER | ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|
| Register / log in | Yes | Login | Login | Login | Login |
| Create complaint | Yes | No | No | No | No |
| View own complaints | Yes | No | No | No | No |
| View assigned complaints | No | Yes | No | No | No |
| View all complaints | No | No | No | Yes | Yes |
| Assign complaints | No | No | No | Yes | Yes |
| Update complaint status | No | Yes* | No | Yes* | Yes* |
| Add/view authorized complaint comments | Own complaint | Assigned complaint | No | Authorized access | Authorized access |
| Simulate transaction | Yes | No | No | No | No |
| View own transactions | Yes | No | No | No | No |
| View/review fraud alerts | No | No | Yes | Yes | Yes |
| Run sentiment analysis endpoint | No | Yes | Yes | Yes | Yes |
| View sentiment statistics | No | No | No | Yes | Yes |
| View operational dashboard | No | No | No | Yes | Yes |
| View Actuator metrics/info | No | No | No | Yes | Yes |

`*` Complaint service-level ownership checks still apply. A support agent is expected to work on assigned complaints; a manager or administrator has broader access.

The authorization rules are enforced through Spring Security method-level annotations and service-level access checks. See the controllers and services for the exact rules.

---

## REST API reference

Base URL for local development: `http://localhost:8080`

Protected endpoints require:

```http
Authorization: Bearer <access-token>
```

### Authentication

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/v1/auth/register` | Public | Register a customer |
| `POST` | `/api/v1/auth/login` | Public | Authenticate and receive a JWT |
| `GET` | `/api/v1/auth/me` | Authenticated | Get the current user's profile |

### Complaints

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/v1/complaints` | CUSTOMER | Create a complaint |
| `GET` | `/api/v1/complaints/my` | CUSTOMER | List the current customer's complaints |
| `GET` | `/api/v1/complaints/assigned` | SUPPORT_AGENT | List complaints assigned to the current agent |
| `GET` | `/api/v1/complaints` | MANAGER, ADMIN | List all complaints (paged) |
| `GET` | `/api/v1/complaints/{complaintId}` | Authenticated roles | Get a complaint after ownership/access validation |
| `POST` | `/api/v1/complaints/{complaintId}/assign` | MANAGER, ADMIN | Assign a support agent |
| `PATCH` | `/api/v1/complaints/{complaintId}/status` | SUPPORT_AGENT, MANAGER, ADMIN | Change complaint status |
| `POST` | `/api/v1/complaints/{complaintId}/comments` | Authorized complaint participants | Add a conversation message |
| `GET` | `/api/v1/complaints/{complaintId}/comments` | Authorized complaint participants | Read conversation messages |

Paged complaint endpoints accept Spring Data `Pageable` query parameters such as `page`, `size`, and `sort`.

### Transactions

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/v1/transactions/simulate` | CUSTOMER | Submit a simulated transaction and calculate risk |
| `GET` | `/api/v1/transactions/my` | CUSTOMER | List the current customer's transactions |

### Fraud alerts

All fraud-alert endpoints require one of `FRAUD_ANALYST`, `MANAGER`, or `ADMIN`.

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/v1/fraud-alerts/open` | FRAUD_ANALYST, MANAGER, ADMIN | List open alerts |
| `GET` | `/api/v1/fraud-alerts` | FRAUD_ANALYST, MANAGER, ADMIN | List all alerts |
| `PATCH` | `/api/v1/fraud-alerts/{alertId}/review` | FRAUD_ANALYST, MANAGER, ADMIN | Update an alert's review status |

Fraud alert statuses:

`OPEN`, `UNDER_REVIEW`, `CONFIRMED_FRAUD`, `NOT_FRAUD`, `RESOLVED`.

### Sentiment

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/v1/sentiment/analyze` | SUPPORT_AGENT, FRAUD_ANALYST, MANAGER, ADMIN | Analyze supplied text and return a result |
| `GET` | `/api/v1/sentiment/statistics` | MANAGER, ADMIN | Return aggregate sentiment counts |

### Analytics

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/v1/analytics/dashboard` | MANAGER, ADMIN | Return operational dashboard metrics |

### Actuator and API documentation

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/actuator/health` | Public | Application health |
| `GET` | `/actuator/health/liveness` | Public | Liveness probe |
| `GET` | `/actuator/health/readiness` | Public | Readiness probe |
| `GET` | `/actuator/info` | MANAGER, ADMIN | Application information |
| `GET` | `/actuator/metrics` | MANAGER, ADMIN | Available metric names |
| `GET` | `/v3/api-docs` | Public unless disabled by profile | OpenAPI specification |
| `GET` | `/swagger-ui.html` | Public unless disabled by profile | Swagger UI |

The production profile disables the Swagger UI and OpenAPI endpoints.

---

## Data model and persistence

### PostgreSQL

Flyway migration scripts are located in `src/main/resources/db/migration`.

| Migration | Main tables | Purpose |
|---|---|---|
| `V1__create_authentication_schema.sql` | `users`, `roles`, `user_roles` | Users, role definitions, and user-role mapping; seeds the five supported roles |
| `V2__create_complaint_schema.sql` | `complaints`, `complaint_assignments` | Complaint records, assignments, and foreign keys to users |
| `V3__create_fraud_detection_schema.sql` | `bank_transactions`, `fraud_alerts` | Simulated transaction records and fraud-alert review state |
| `V4__create_event_outbox.sql` | `event_outbox` | Durable event publication records and retry state |

Hibernate is configured with `ddl-auto: validate`; Flyway owns schema creation and evolution.

### MongoDB

MongoDB stores:

- `complaint_conversations`: complaint discussion messages, author information, and timestamps.
- `sentiment_analyses`: sentiment output, detected keywords, urgency/dissatisfaction flags, and analysis timestamps.

These documents refer to relational complaint identifiers as string values. PostgreSQL and MongoDB do not participate in a shared ACID transaction.

### Redis

Redis is used for:

- Transaction velocity counters with a configured time window.
- Spring Cache storage for the operational analytics dashboard.

The analytics cache TTL is configured through `smartbank.analytics.cache-ttl-seconds` (30 seconds by default).

---

## Event-driven processing

The application writes events to `event_outbox` as part of the same PostgreSQL transaction as complaint or transaction creation. The scheduled outbox publisher then:

1. Claims a batch of eligible outbox records.
2. Publishes each payload to Kafka using its configured topic and event key.
3. Marks successful records as `PUBLISHED`.
4. Records failures and schedules retry attempts.
5. Marks records as `FAILED` after the configured maximum attempt count.

Current topics:

- `smartbank.complaint.created`
- `smartbank.transaction.created`

The outbox is a publisher-side reliability pattern. It does not guarantee exactly-once delivery. Consumers must be designed for duplicate messages and should persist processed event IDs before applying side effects.

---

## Fraud risk scoring

The fraud engine calculates a deterministic score using three indicators. The current implementation uses the following weights:

| Indicator | Condition | Score contribution |
|---|---|---:|
| Transaction amount | At or above medium amount threshold | +20 |
| Transaction amount | At or above high amount threshold | +35 instead of +20 |
| New beneficiary | `newBeneficiary = true` | +25 |
| Transaction velocity | At or above medium velocity count | +25 |
| Transaction velocity | At or above high velocity count | +40 instead of +25 |

The score is capped at 100.

Risk-level mapping:

| Score | Risk level |
|---:|---|
| 0–24 | `LOW` |
| 25–49 | `MEDIUM` |
| 50–74 | `HIGH` |
| 75–100 | `CRITICAL` |

A fraud alert is created when the score reaches the configured `smartbank.fraud.alert-score-threshold` (50 by default). The medium/high amount thresholds and velocity counts are also configurable.

These are demonstration rules, not statistically calibrated risk probabilities. The Redis counter is an approximate velocity signal and is not part of the PostgreSQL transaction. A database rollback does not automatically roll back a Redis increment.

---

## Sentiment analysis

The local sentiment engine tokenizes English alphabetic words and looks them up in a banking-oriented positive/negative dictionary. It applies weighted terms, a simple preceding-token negation check, and an immediately preceding intensifier check.

Sentiment labels:

- `NEGATIVE` when the normalized score is at or below -15.
- `NEUTRAL` when the score is between -15 and +15.
- `POSITIVE` when the score is at or above +15.

Sentiment levels:

- `CRITICAL` when urgency is detected and the sentiment is negative.
- `HIGH` when the absolute score is at least 65.
- `MEDIUM` when the absolute score is at least 30.
- `LOW` otherwise.

The service also returns detected positive, negative, and urgency keywords, a confidence-like heuristic, and an explanation. The confidence value is not a calibrated probability.

Known limitations include sarcasm, context-dependent language, multilingual text, spelling variations, complex negation, and domain terms whose meaning depends on surrounding context. The engine should be treated as an explainable portfolio demonstration, not a substitute for validated NLP in a live banking workflow.

---

## Configuration

Configuration is split between `application.yml` and profile-specific files:

- `application.yml`: common defaults and shared configuration.
- `application-dev.yml`: local development overrides.
- `application-docker.yml`: service hostnames for Docker networking.
- `application-prod.yml`: production-oriented external configuration and disabled API documentation.

The default active profile is `local`. There is no separate `application-local.yml`; the base configuration provides local defaults. Select `dev`, `docker`, or `prod` explicitly when needed.

### Important environment variables

| Variable | Purpose | Local default / example |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Spring profile | `local` |
| `SERVER_PORT` / `PORT` | HTTP port | `8080` |
| `DATABASE_URL` | JDBC connection URL | `jdbc:postgresql://localhost:5432/smartbank` |
| `DATABASE_USERNAME` | PostgreSQL username | `smartbank` |
| `DATABASE_PASSWORD` | PostgreSQL password | `local-dev-password` |
| `MONGODB_URI` | MongoDB connection URI | `mongodb://localhost:27017/smartbank` |
| `REDIS_HOST` | Redis hostname | `localhost` locally, `redis` in Compose |
| `REDIS_PORT` | Redis port | `6379` |
| `REDIS_PASSWORD` | Redis password | Empty for local Compose |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka bootstrap servers | `localhost:19092` locally, `kafka:9092` in Compose |
| `JWT_SECRET` | JWT signing secret | Set a private random secret; never commit it |
| `BANKING_API_BASE_URL` | Placeholder external banking API URL | `https://api.example.com` |

`src/main/resources/.env.example` is a template. Copy it to a root-level `.env` only if you need Compose variable interpolation. The supplied example values are for local development, not production.

For production, provide all required database, MongoDB, Redis, Kafka, and JWT settings through the deployment environment or a secrets manager. Use TLS, authentication, network restrictions, managed backups, and appropriately strong credentials. Do not use the Docker profile's default JWT secret in a public deployment.

---

## Run with Docker Compose

### Prerequisites

- Docker Engine or Docker Desktop with Compose support.
- Ports `5432`, `6379`, `8080`, `9092`, `19092`, and `27017` available, unless you change the Compose port mappings.

### Start the complete application

From the repository root:

```bash
# Optional: create a root .env file for Compose variable overrides
cp src/main/resources/.env.example .env

# Replace JWT_SECRET in .env with a strong local-only random value.

# Build the application image and start the application plus infrastructure
docker compose --project-directory . -f src/main/resources/compose.yaml up --build -d
```

The Compose stack starts:

| Container | Purpose | Host port |
|---|---|---:|
| `smartbank-app` | Spring Boot API | `8080` |
| `smartbank-postgres` | PostgreSQL | `5432` |
| `smartbank-mongodb` | MongoDB | `27017` |
| `smartbank-redis` | Redis | `6379` |
| `smartbank-kafka` | Kafka broker | `9092`, `19092` |

The application uses the `docker` Spring profile and Docker service names to connect to its dependencies.

### Verify startup

```bash
docker compose --project-directory . -f src/main/resources/compose.yaml ps

docker compose --project-directory . -f src/main/resources/compose.yaml logs -f app
```

Health endpoint:

```text
http://localhost:8080/actuator/health
```

Swagger UI (not disabled in the Docker profile):

```text
http://localhost:8080/swagger-ui.html
```

### Stop the stack

```bash
docker compose --project-directory . -f src/main/resources/compose.yaml down
```

To remove the persisted local database and broker data as well (destructive):

```bash
docker compose --project-directory . -f src/main/resources/compose.yaml down -v
```

---

## Run locally without containerizing the application

This option runs PostgreSQL, MongoDB, Redis, and Kafka in Docker while running Spring Boot from your machine.

### 1. Start infrastructure only

```bash
docker compose --project-directory . -f src/main/resources/compose.yaml up -d postgres mongodb redis kafka
```

### 2. Run the Spring Boot application

Use Java 21. From the project root:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

On Windows Command Prompt:

```bat
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

The `dev` profile uses local service addresses and the base configuration's local JWT fallback. For a real environment, set a private `JWT_SECRET` and override all credentials.

---

## Build and test

Run the test suite:

```bash
./mvnw test
```

Package the application:

```bash
./mvnw clean package
```

Build without running tests (used by the supplied Dockerfile):

```bash
./mvnw -DskipTests package
```

The current test source tree includes:

- `SmartbankApplicationTests`: Spring application context smoke test.
- `LocalSentimentAnalysisServiceTest`: local sentiment engine tests.
- `FraudRiskScoringServiceTest`: fraud scoring rule tests.
- `OperationalAnalyticsServiceTest`: analytics aggregation test.

A passing unit test suite does not replace integration testing against real PostgreSQL, MongoDB, Redis, and Kafka services. Verify migrations, application startup, event delivery, and endpoint authorization in a disposable test environment before deployment.

---

## Example API workflow

The examples below assume the API is running at `http://localhost:8080`.

### 1. Register a customer

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{
    "fullName": "Aarav Sharma",
    "email": "aarav@example.com",
    "password": "ChangeMe123!"
  }'
```

Registration creates a customer account. It does not return an access token.

### 2. Log in

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{
    "email": "aarav@example.com",
    "password": "ChangeMe123!"
  }'
```

Copy the `token` value from the response and set it in your terminal:

```bash
export TOKEN='<access-token-from-login-response>'
```

For PowerShell:

```powershell
$env:TOKEN = '<access-token-from-login-response>'
```

### 3. Get the authenticated profile

```bash
curl http://localhost:8080/api/v1/auth/me \
  -H "Authorization: Bearer $TOKEN"
```

### 4. Create a complaint

```bash
curl -X POST http://localhost:8080/api/v1/complaints \
  -H 'Content-Type: application/json' \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "category": "TRANSACTION_FAILURE",
    "subject": "Money debited but transfer failed",
    "description": "My account was debited but the beneficiary has not received the transfer. Please investigate this transaction urgently."
  }'
```

The service stores the complaint, records a complaint-created outbox event, and runs sentiment analysis on the subject and description.

### 5. Simulate a transaction

```bash
curl -X POST http://localhost:8080/api/v1/transactions/simulate \
  -H 'Content-Type: application/json' \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "amount": 125000.00,
    "currency": "INR",
    "beneficiaryReference": "BENEFICIARY-NEW-001",
    "newBeneficiary": true,
    "locationCode": "IN-MH",
    "deviceReference": "DEVICE-DEMO-01"
  }'
```

The API records a simulated transaction, calculates a score, and creates a fraud alert if the configured threshold is reached.

### 6. View customer transactions

```bash
curl http://localhost:8080/api/v1/transactions/my \
  -H "Authorization: Bearer $TOKEN"
```

### Staff-only workflows

The examples above create only a customer role. To test complaint assignment, fraud-alert review, sentiment statistics, and operational analytics, provision test staff accounts with the required roles through a controlled local database/admin setup. Do not add a public role-selection field to registration.

---

## Observability and API documentation

- Health: `GET /actuator/health`
- Liveness: `GET /actuator/health/liveness`
- Readiness: `GET /actuator/health/readiness`
- Info: `GET /actuator/info` (manager/admin)
- Metrics: `GET /actuator/metrics` (manager/admin)
- OpenAPI JSON: `/v3/api-docs`
- Swagger UI: `/swagger-ui.html`

The correlation filter reads an incoming `X-Correlation-ID` only when it matches the application's safe character/length rule; otherwise it generates an ID. The response includes the correlation ID so a caller can relate an API response to application logs.

The production profile disables Swagger and OpenAPI endpoints. Actuator exposure is intentionally limited; do not expose sensitive operational endpoints publicly.

---

## Project structure

```text
smartbank/
├── .mvn/                          # Maven Wrapper support files
├── src/
│   ├── main/
│   │   ├── java/com/smartbank/smartbank/
│   │   │   ├── auth/               # Registration, login, JWT, security, roles
│   │   │   ├── complaint/          # Complaints, assignments, conversations
│   │   │   ├── sentiment/           # Dictionary and local sentiment engine
│   │   │   ├── fraud/               # Simulated transactions and fraud alerts
│   │   │   ├── analytics/           # Operational dashboard
│   │   │   ├── events/              # Outbox and event payloads
│   │   │   ├── common/              # Exceptions, API errors, correlation IDs
│   │   │   ├── config/              # Cache, OpenAPI, platform, scheduling config
│   │   │   └── SmartBankApplication.java
│   │   └── resources/
│   │       ├── db/migration/        # Flyway SQL migrations
│   │       ├── application.yml      # Shared application configuration
│   │       ├── application-dev.yml
│   │       ├── application-docker.yml
│   │       ├── application-prod.yml
│   │       ├── compose.yaml         # Local infrastructure and app stack
│   │       └── .env.example         # Local environment template
│   └── test/java/com/smartbank/smartbank/
│       ├── SmartbankApplicationTests.java
│       ├── sentiment/               # Sentiment unit tests
│       ├── fraud/                   # Fraud scoring unit tests
│       └── analytics/               # Analytics service test
├── Dockerfile
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

---

## Known limitations and production considerations

This repository is a portfolio implementation. Before using a similar design in a real banking environment, address at least the following:

1. **Simulated transactions only.** There is no connection to a core banking ledger, payment switch, card processor, or real transaction authorization system.
2. **Rule-based fraud scoring.** The current score is explainable but heuristic. It has not been trained, calibrated, validated, or benchmarked against labelled fraud data.
3. **No transaction blocking.** A suspicious result creates an alert; it does not stop or reverse a transaction.
4. **Rule-based sentiment.** The local dictionary approach has limited language coverage and cannot reliably understand sarcasm or nuanced context.
5. **No distributed transaction across databases.** PostgreSQL and MongoDB operations are not atomic together. Complaint sentiment persistence and conversation writes require retry/reconciliation strategies for stronger consistency.
6. **At-least-once Kafka publishing.** Outbox delivery can duplicate messages. A future consumer must implement idempotency and durable deduplication.
7. **No Kafka consumers included.** This version publishes complaint and transaction events but does not include downstream consumer services.
8. **Velocity counters are approximate.** Redis updates are separate from PostgreSQL transactions and can remain incremented after a database rollback.
9. **No idempotency key for simulated transaction requests.** A client retry can create another simulated transaction.
10. **Privileged role provisioning is external to public registration.** A controlled administrative workflow should be built before operating with real staff accounts.
11. **Operational hardening is still required.** Production deployment needs TLS, secret management, database authentication, least-privilege service accounts, network policy, backups, retention policy, monitoring, alerting, and security testing.
12. **Cross-store analytics are eventually consistent.** PostgreSQL and MongoDB counts may reflect slightly different points in time; Redis caching can make dashboard values stale for the configured TTL.

Do not expose a development deployment to the public internet with the sample passwords, fallback secrets, or unauthenticated local infrastructure settings.

---

## Roadmap

Potential next engineering milestones:

- Add idempotency keys to transaction simulation.
- Add Kafka consumers with an inbox/deduplication table.
- Add retry and reconciliation for MongoDB persistence workflows.
- Add a controlled staff-user provisioning and role-management workflow.
- Add integration tests using Testcontainers for PostgreSQL, MongoDB, Redis, and Kafka.
- Add API contract tests and security/authorization tests for every role.
- Add pagination and filtering to fraud-alert and transaction history endpoints.
- Add audit trails for complaint status changes and fraud-alert reviews.
- Add configurable currency/amount policies and stronger request validation.
- Add model evaluation and labelled datasets before considering ML-based risk or sentiment models.
- Migrate the temporary Jackson 2 compatibility usage to Jackson 3 APIs where required by the Spring Boot 4 stack.
- Add CI with Maven test, static analysis, dependency scanning, and container image scanning.

---

## Contributing

Contributions should preserve the existing modular package structure and keep business logic in services rather than controllers.

Suggested workflow:

1. Create a feature branch.
2. Make the smallest change that solves the problem.
3. Add or update unit and integration tests.
4. Run `./mvnw test` and `./mvnw clean package`.
5. Update this README when endpoints, configuration, migrations, or behavior change.
6. Never commit secrets, local `.env` files, database dumps, or generated build output.

For schema changes, add a new Flyway migration. Do not edit a migration that has already been applied to a shared environment.

## License

No license file is included in this repository. Add a `LICENSE` file before presenting the project as open source, and choose a license that matches how you want others to use, modify, and distribute the code.
