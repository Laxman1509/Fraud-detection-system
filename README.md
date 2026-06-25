# Fraud Detection System

Final-year major project built to demonstrate a hybrid fraud detection pipeline using Spring Boot, Kafka, Redis, PostgreSQL, and a React dashboard.

## What This Project Demonstrates

- Transaction ingestion through REST APIs
- Duplicate prevention and state tracking with Redis
- Asynchronous processing through Kafka
- Hybrid fraud scoring using rule checks and behavioral signals
- Audit-ready persistence in PostgreSQL
- Submission-friendly frontend for demo and viva presentation

## Current Project Structure

```text
Fraud Detection System/
|-- src/
|   |-- main/java/com/frauddetection/system/
|   |   |-- audit/
|   |   |-- config/
|   |   |-- controller/
|   |   |-- dto/
|   |   |-- ingestion/
|   |   |-- redis/
|   |   |-- rules/
|   |   `-- service/
|   |-- main/resources/
|   `-- test/
|-- frontend/
|   |-- src/
|   |-- package.json
|   `-- vite.config.js
|-- db/
|   |-- schema.sql
|   |-- seed.sql
|   `-- README.md
|-- docker-compose.yml
`-- pom.xml
```

## Backend Modules

- `controller`: REST endpoints for transactions and dashboard overview
- `service`: scoring, audit, alert, dashboard, and orchestration logic
- `rules`: amount, channel, device, and location rule checks
- `redis`: duplicate protection, status cache, and behavioral profiling
- `ingestion`: Kafka producer and consumer flow
- `audit`: PostgreSQL entity and repository for persisted decisions

## Frontend Modules

- Project overview and architecture summary
- Fraud threshold explanation cards
- Transaction submission form
- Transaction status lookup
- Recent audit log table
- Single transaction audit search

## Database Design

Primary persisted table:

- `audit_logs`
  - `transaction_id`
  - `user_id`
  - `amount`
  - `location`
  - `channel`
  - `device_id`
  - `score`
  - `decision`
  - `triggered_rules`
  - `alert_raised`
  - `created_at`

Schema and sample records are available in [`db`](C:\Users\Laxman Sah\Desktop\Fraud Detection System\db).

## Decision Logic

- `0-39`: `ALLOW`
- `40-74`: `STEP_UP`
- `75-100`: `BLOCK`
- Duplicate transaction IDs are rejected before queueing

## API Endpoints

- `POST /api/v1/transactions`
- `GET /api/v1/transactions/status/{transactionId}`
- `GET /api/v1/transactions/audit-logs`
- `GET /api/v1/transactions/audit-logs/{transactionId}`
- `GET /api/v1/dashboard/overview`

## Local Run

### 1. Start infrastructure

```powershell
docker compose up -d
```

### 2. Start backend

```powershell
.\mvnw.cmd spring-boot:run
```

Backend default port:

- `8099`

### 3. Start frontend

```powershell
cd frontend
copy .env.example .env
npm install
npm run dev
```

Frontend default URL:

- `http://localhost:5173`

## Default Environment Values

- PostgreSQL database: `frauddb`
- PostgreSQL username: `postgres`
- PostgreSQL password: `postgres`
- Redis port: `6379`
- Kafka bootstrap server: `localhost:9092`
- Frontend allowed origin: `http://localhost:5173`

## Test

```powershell
.\mvnw.cmd test
cd frontend
npm run build
```

## Academic Positioning

For project report and viva, present this as a `hybrid fraud detection system` that combines:

- rule-based fraud checks
- behavioral risk scoring
- asynchronous transaction processing
- audit logging for traceability

That framing is accurate to the implementation and easier to defend than claiming a full production banking platform.

""  
