# Fraud Detection System - College Project Report

## 1. Project Title

**Fraud Detection System**

## 2. Abstract

The Fraud Detection System is a web-based application developed to identify suspicious financial transactions using a hybrid rule-based fraud scoring approach. The system accepts transaction details from a frontend dashboard, validates the request, prevents duplicate transaction processing, sends the transaction through Kafka for asynchronous processing, calculates a fraud risk score, stores the final decision in PostgreSQL, and displays audit information on a React dashboard.

The project demonstrates important real-world concepts such as REST API development, message queue processing, Redis caching, PostgreSQL persistence, fraud rule evaluation, audit logging, and frontend dashboard design. The system classifies transactions into three decisions: `ALLOW`, `STEP_UP`, and `BLOCK`.

## 3. Introduction

With the growth of digital payments, online banking, and e-commerce, fraud detection has become an important requirement for financial systems. A fraud detection system checks incoming transaction details and identifies whether the transaction appears safe, suspicious, or highly risky.

This project implements a simplified but practical fraud detection pipeline. It is suitable for academic demonstration because it clearly shows how transaction data flows from frontend to backend, how background processing works through Kafka, how Redis is used for fast state tracking, and how final audit records are saved in a database.

## 4. Problem Statement

Manual fraud checking is slow, inconsistent, and not suitable for high transaction volume. A system is required that can automatically receive transaction data, analyze risk, prevent duplicate processing, store audit history, and provide a dashboard for monitoring and demonstration.

This project solves the problem by building a fraud detection system using Spring Boot, Kafka, Redis, PostgreSQL, and React.

## 5. Objectives

- To build a REST API for transaction submission.
- To validate transaction data before processing.
- To prevent duplicate transaction IDs using Redis.
- To process transactions asynchronously using Kafka.
- To calculate fraud risk using configurable rules.
- To store final fraud decisions in PostgreSQL.
- To provide a frontend dashboard for transaction submission, status checking, and audit viewing.
- To create a project suitable for college viva and final presentation.

## 6. Scope

### Included

- Transaction submission.
- Duplicate transaction prevention.
- Kafka-based asynchronous processing.
- Fraud scoring using rules and behavioral checks.
- Redis-based transaction status tracking.
- PostgreSQL audit logging.
- Dashboard overview.
- Recent audit log display.
- Transaction status lookup.
- Backend controller tests.

### Not Included

- Real banking/payment gateway integration.
- Login and role-based authentication.
- Production-level security hardening.
- A trained machine learning model.
- Full deployment pipeline.

## 7. Technologies Used

| Layer | Technology | Use |
|---|---|---|
| Backend Language | Java 21 | Main backend development |
| Backend Framework | Spring Boot 3.5.13 | REST API, services, configuration |
| API Layer | Spring Web | HTTP endpoints |
| Validation | Jakarta Validation | Request field validation |
| Database | PostgreSQL 16 | Audit log storage |
| ORM | Spring Data JPA / Hibernate | Database access |
| Cache | Redis 7 | Duplicate prevention, status, velocity, profile storage |
| Messaging | Apache Kafka | Asynchronous transaction processing |
| Frontend | React 19 | Dashboard UI |
| Frontend Tool | Vite | Frontend build and development |
| UI Styling | Bootstrap 5 | Responsive interface |
| Testing | JUnit 5, MockMvc | Backend API testing |
| Build Tool | Maven | Backend build and dependencies |
| Containers | Docker Compose | Local PostgreSQL, Redis, Kafka setup |

## 8. Project Structure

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
|-- pom.xml
|-- README.md
`-- Fraud_Detection_Project_Report.md
```

## 9. System Architecture

```text
React Frontend
      |
      v
Spring Boot REST API
      |
      |-- Redis: duplicate check and queued status
      |
      v
Kafka Topic: fraud-transactions
      |
      v
Kafka Consumer
      |
      v
Fraud Scoring Service
      |
      |-- Rule Engine
      |-- Redis Risk Profile
      |
      v
PostgreSQL Audit Logs
      |
      v
Dashboard / Status / Audit APIs
```

Diagram files added for presentation:

- `diagrams/dfd-level-0.svg`
- `diagrams/dfd-level-1.svg`
- `diagrams/er-diagram.svg`
- `diagrams/system-architecture.svg`
- `diagrams/use-case-diagram.svg`
- `PROJECT_DIAGRAMS.md`

## 10. Working Flow

1. User submits transaction details from the React dashboard.
2. Spring Boot receives the transaction through `POST /api/v1/transactions`.
3. Backend validates required fields such as transaction ID, user ID, amount, location, channel, and device ID.
4. Redis reserves the transaction ID to prevent duplicate submission.
5. The transaction is published to Kafka topic `fraud-transactions`.
6. Kafka consumer reads the transaction from the topic.
7. Fraud scoring service applies rules and Redis-backed behavioral checks.
8. A risk score from 0 to 100 is calculated.
9. The system converts the score into `ALLOW`, `STEP_UP`, or `BLOCK`.
10. Audit details are saved in PostgreSQL.
11. Redis is updated with the final processed status.
12. The frontend can display status, recent audit logs, and dashboard counts.

## 11. Backend Modules

### Controller Module

Package:

```text
com.frauddetection.system.controller
```

Important classes:

- `TransactionController`
- `DashboardController`
- `ApiExceptionHandler`

Responsibilities:

- Exposes REST endpoints.
- Handles transaction submission.
- Handles status lookup.
- Handles audit log lookup.
- Handles dashboard overview.
- Returns validation and error responses.

### DTO Module

Package:

```text
com.frauddetection.system.dto
```

Important DTOs:

- `TransactionRequest`
- `TransactionSubmissionResponse`
- `TransactionStatusResponse`
- `TransactionResponse`
- `AuditLogResponse`
- `DashboardOverviewResponse`
- `FraudDecision`

Responsibilities:

- Defines API request and response structure.
- Keeps data transfer clean and readable.
- Applies validation annotations.

### Ingestion Module

Package:

```text
com.frauddetection.system.ingestion
```

Important classes:

- `TransactionEventPublisher`
- `TransactionEventConsumer`

Responsibilities:

- Converts transaction request into JSON.
- Publishes transaction events to Kafka.
- Consumes transaction events from Kafka.
- Calls fraud processing logic in the background.

### Rules Module

Package:

```text
com.frauddetection.system.rules
```

Rules implemented:

- `AmountRule`: detects high-value transactions.
- `LocationRule`: detects transactions outside India.
- `DeviceRiskRule`: detects temporary, unknown, or very short device IDs.
- `ChannelRule`: adds risk for batch channel transactions.

### Redis Module

Package:

```text
com.frauddetection.system.redis
```

Important classes:

- `TransactionStateCacheService`
- `RiskProfileCacheService`

Responsibilities:

- Stores transaction state such as `QUEUED`, `PROCESSED`, and `FAILED`.
- Prevents duplicate transaction IDs.
- Tracks user transaction velocity.
- Stores recent user and device locations.

### Service Module

Package:

```text
com.frauddetection.system.service
```

Important classes:

- `FraudService`
- `FraudScoringService`
- `AuditService`
- `AlertService`
- `DashboardService`

Responsibilities:

- Coordinates transaction submission and processing.
- Applies fraud scoring logic.
- Saves audit logs.
- Decides whether alert should be raised.
- Builds dashboard summary data.

### Audit Module

Package:

```text
com.frauddetection.system.audit
```

Important classes:

- `AuditLog`
- `AuditLogRepository`

Responsibilities:

- Maps audit log data to the `audit_logs` table.
- Provides database access for audit search and dashboard counts.

## 12. Frontend Functionalities

The frontend is built using React, Vite, and Bootstrap. It provides a single dashboard for demonstration.

Frontend features:

- Project overview.
- Technology stack display.
- Decision threshold display.
- Transaction submission form.
- Transaction status lookup.
- Recent audit logs table.
- Audit search by transaction ID.
- Visual badges for transaction status and fraud decision.

Important files:

- `frontend/src/App.jsx`
- `frontend/src/api.js`
- `frontend/src/styles.css`

## 13. Fraud Scoring Logic

The system calculates a fraud score by adding points from multiple rules.

| Check | Condition | Score |
|---|---|---|
| High Amount | Amount greater than 50000 | +50 |
| Foreign Location | Location is not India | +30 |
| Risky Device | Device starts with `temp` or `unknown`, or length below 6 | +20 |
| Batch Channel | Channel is `batch` | +10 |
| User Velocity | User crosses velocity threshold | +25 |
| Location Change | User/device location changes from recent profile | +15 |
| Combined Signal | High amount and foreign location together | +10 |

The final score is capped at 100.

## 14. Fraud Decision Policy

| Score Range | Decision | Meaning |
|---|---|---|
| 0-39 | `ALLOW` | Transaction appears safe |
| 40-74 | `STEP_UP` | Extra verification required |
| 75-100 | `BLOCK` | Transaction is highly risky |

## 15. Example Scenarios

### Safe Transaction

```text
transactionId: TXN-SAFE-1
userId: USER-01
amount: 4500
location: India
channel: web
deviceId: trusted-device-1
```

Expected result:

```text
Decision: ALLOW
```

### Risky Transaction

```text
transactionId: TXN-RISK-1
userId: USER-02
amount: 62000
location: USA
channel: web
deviceId: temp123
```

Expected scoring:

```text
High amount: +50
Foreign location: +30
Risky device: +20
Combined signal: +10
Final score after cap: 100
Decision: BLOCK
```

## 16. API Endpoints

### Submit Transaction

```text
POST /api/v1/transactions
```

Sample request:

```json
{
  "transactionId": "TXN-1001",
  "userId": "USER-01",
  "amount": 62000,
  "location": "USA",
  "channel": "web",
  "deviceId": "temp123"
}
```

Sample response:

```json
{
  "transactionId": "TXN-1001",
  "status": "QUEUED",
  "message": "Transaction queued for Kafka-based fraud analysis"
}
```

### Get Transaction Status

```text
GET /api/v1/transactions/status/{transactionId}
```

### Get Recent Audit Logs

```text
GET /api/v1/transactions/audit-logs
```

### Get Audit Log By Transaction ID

```text
GET /api/v1/transactions/audit-logs/{transactionId}
```

### Get Dashboard Overview

```text
GET /api/v1/dashboard/overview
```

## 17. Database Design

Main table:

```text
audit_logs
```

| Column | Purpose |
|---|---|
| `id` | Primary key |
| `transaction_id` | Unique transaction ID |
| `user_id` | User ID |
| `amount` | Transaction amount |
| `location` | Transaction location |
| `channel` | Transaction source channel |
| `device_id` | Device identifier |
| `score` | Fraud risk score |
| `decision` | `ALLOW`, `STEP_UP`, or `BLOCK` |
| `triggered_rules` | Rules that affected score |
| `alert_raised` | Alert status |
| `created_at` | Audit creation timestamp |

Indexes are created on:

- `transaction_id`
- `decision`
- `created_at`

## 18. Configuration

Main backend configuration:

```text
src/main/resources/application.yaml
```

Default values:

| Setting | Value |
|---|---|
| Backend port | `8099` |
| Database | `frauddb` |
| PostgreSQL port | `5434` |
| Redis port | `6379` |
| Kafka server | `localhost:9092` |
| Kafka topic | `fraud-transactions` |
| Frontend URL | `http://localhost:5173` |

## 19. Testing

The project includes backend tests using JUnit 5, Spring Boot Test, and MockMvc.

Tests cover:

- Valid transaction submission.
- Invalid transaction validation.
- Transaction status endpoint.
- Recent audit logs endpoint.
- Audit log by transaction ID.
- Dashboard overview endpoint.
- Application context loading.

Test files:

- `TransactionControllerTest.java`
- `DashboardControllerTest.java`
- `FraudDetectionSystemApplicationTests.java`

## 20. How to Run

### Start infrastructure

```powershell
docker compose up -d
```

### Start backend

```powershell
.\mvnw.cmd spring-boot:run
```

Backend:

```text
http://localhost:8099
```

### Start frontend

```powershell
cd frontend
copy .env.example .env
npm install
npm run dev
```

Frontend:

```text
http://localhost:5173
```

## 21. Presentation Demo Flow

Use this flow during college presentation:

1. Open the frontend dashboard.
2. Explain the project overview and technology stack.
3. Explain the fraud score thresholds.
4. Submit a safe transaction.
5. Submit a risky transaction.
6. Check transaction status.
7. Refresh recent audit logs.
8. Search audit by transaction ID.
9. Explain backend flow: REST API, Redis, Kafka, scoring service, PostgreSQL.

## 22. Strengths

- Clean modular backend structure.
- Uses modern Java and Spring Boot.
- Demonstrates Kafka-based asynchronous processing.
- Uses Redis for duplicate prevention and behavioral state.
- Stores audit logs for traceability.
- Provides a dashboard suitable for college demo.
- Includes automated backend tests.
- Risk values are configurable.

## 23. Limitations

- Fraud logic is rule-based, not a trained machine learning model.
- Authentication is not implemented.
- No real banking/payment gateway integration.
- Kafka retry and dead-letter handling are limited.
- No admin panel for rule configuration.
- Frontend is designed for demonstration, not full production use.

## 24. Future Scope

- Add login and role-based access.
- Add real-time updates using WebSocket.
- Add charts and analytics.
- Add admin panel for risk configuration.
- Add machine learning fraud model.
- Add email/SMS alerting.
- Add transaction history by user.
- Add production deployment configuration.
- Add stronger security controls.

## 25. Conclusion

The Fraud Detection System successfully demonstrates a complete transaction fraud analysis flow. It accepts transaction data, validates input, prevents duplicate processing, queues transactions through Kafka, evaluates fraud risk using rules and Redis-backed behavioral checks, stores final decisions in PostgreSQL, and displays results on a React dashboard.

This project is suitable for college presentation because it includes clear architecture, practical technologies, understandable fraud logic, database usage, frontend interaction, audit logging, and test coverage.
