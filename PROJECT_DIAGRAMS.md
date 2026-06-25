# Fraud Detection System - Project Diagrams

This file contains Mermaid diagram source for the project. You can use these diagrams in your college report or presentation. Standalone SVG versions are also available in the `diagrams` folder.

## 1. DFD Level 0 - Context Diagram

```mermaid
flowchart LR
    User[User / Student Demo Operator]
    System((Fraud Detection System))
    Dashboard[Dashboard Viewer]
    DB[(PostgreSQL Audit Database)]

    User -- Transaction details --> System
    System -- Queue acknowledgement / status / decision --> User
    Dashboard -- Dashboard and audit request --> System
    System -- Overview statistics / audit logs --> Dashboard
    System -- Stores fraud decision and audit record --> DB
    DB -- Audit history --> System
```

## 2. DFD Level 1

```mermaid
flowchart LR
    User[User]
    Dashboard[Dashboard]

    P1((1.0 Receive Transaction))
    P2((2.0 Validate and Reserve Transaction))
    P3((3.0 Queue Transaction Event))
    P4((4.0 Analyze Fraud Risk))
    P5((5.0 Save Audit and Update Status))
    P6((6.0 Provide Status and Dashboard Data))

    D1[(D1 Redis Cache)]
    D2[(D2 Kafka Topic)]
    D3[(D3 PostgreSQL Audit Logs)]

    User -- Transaction form data --> P1
    P1 -- Validatable transaction request --> P2
    P2 -- Duplicate check / queued state --> D1
    D1 -- Reservation result --> P2
    P2 -- Accepted transaction --> P3
    P3 -- Transaction event --> D2
    D2 -- Queued event --> P4
    P4 -- Velocity and recent profile lookup --> D1
    D1 -- Behavioral signals --> P4
    P4 -- Score, decision, triggered rules --> P5
    P5 -- Processed status --> D1
    P5 -- Audit record --> D3
    Dashboard -- Status / audit / overview request --> P6
    P6 -- Reads status --> D1
    P6 -- Reads audit and counts --> D3
    P6 -- Status, logs, counts --> Dashboard
```

## 3. ER Diagram

```mermaid
erDiagram
    USER ||--o{ TRANSACTION : submits
    DEVICE ||--o{ TRANSACTION : used_for
    TRANSACTION ||--|| AUDIT_LOG : generates
    TRANSACTION ||--o{ TRIGGERED_RULE : triggers
    FRAUD_RULE ||--o{ TRIGGERED_RULE : matched_by
    DECISION ||--o{ AUDIT_LOG : assigned_to
    AUDIT_LOG ||--o| ALERT : raises

    USER {
        string user_id PK
        int velocity_count
        string last_location
    }

    DEVICE {
        string device_id PK
        string last_location
        string risk_type
    }

    TRANSACTION {
        string transaction_id PK
        string user_id FK
        string device_id FK
        double amount
        string location
        string channel
        string status
        datetime submitted_at
    }

    FRAUD_RULE {
        string rule_id PK
        string rule_name
        string condition
        double score_weight
    }

    TRIGGERED_RULE {
        string transaction_id FK
        string rule_id FK
        string reason
        double score_added
    }

    DECISION {
        string decision_code PK
        string description
        double min_score
        double max_score
    }

    AUDIT_LOG {
        long id PK
        string transaction_id FK
        double score
        string decision_code FK
        string triggered_rules
        boolean alert_raised
        datetime created_at
    }

    ALERT {
        string alert_id PK
        long audit_id FK
        string alert_type
        string status
        datetime raised_at
    }
```

## 4. System Architecture Diagram

```mermaid
flowchart TB
    subgraph Client["Client Layer"]
        React["React + Vite Dashboard"]
    end

    subgraph Backend["Spring Boot Backend"]
        Controllers["REST Controllers"]
        Services["Fraud, Audit, Dashboard Services"]
        Rules["Rule Engine"]
        DTOs["DTOs and Validation"]
    end

    subgraph Messaging["Messaging Layer"]
        Kafka["Kafka Topic: fraud-transactions"]
    end

    subgraph Cache["Cache Layer"]
        Redis["Redis: status, duplicate check, velocity, profile"]
    end

    subgraph Database["Persistence Layer"]
        Postgres["PostgreSQL: audit_logs"]
    end

    React -- HTTP API calls --> Controllers
    Controllers -- validated request/response --> DTOs
    Controllers -- submit/status/audit/overview --> Services
    Services -- duplicate reservation and status --> Redis
    Services -- publish transaction event --> Kafka
    Kafka -- consume queued event --> Services
    Services -- apply fraud checks --> Rules
    Rules -- rule results --> Services
    Services -- audit record --> Postgres
    Services -- dashboard counts and logs --> Controllers
    Controllers -- JSON response --> React
```

## 5. Use Case Diagram

```mermaid
flowchart LR
    User["User / Demo Operator"]
    Evaluator["Project Evaluator / Admin"]

    subgraph System["Fraud Detection System"]
        UC1(("Submit Transaction"))
        UC2(("Track Transaction Status"))
        UC3(("Search Transaction Audit"))
        UC4(("View Recent Audit Logs"))
        UC5(("View Dashboard Overview"))
        UC6(("Analyze Fraud Risk"))
        UC7(("Generate Fraud Decision"))
        UC8(("Raise Alert"))
    end

    User --> UC1
    User --> UC2
    User --> UC3
    Evaluator --> UC4
    Evaluator --> UC5
    Evaluator --> UC3

    UC1 -. includes .-> UC6
    UC6 -. includes .-> UC7
    UC7 -. extends when risky .-> UC8
```
