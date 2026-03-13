# 🔐 Real-Time Payment Fraud Detection System

A production-grade, event-driven microservices backend that detects payment fraud in real-time using Apache Kafka, Redis, and Spring Boot.

---

## 🏗️ Architecture Overview

```
Client (Postman)
      │
      ▼
┌─────────────┐
│ API Gateway │  :8080  (routes all requests)
└──────┬──────┘
       │
  ┌────┴─────────────────────────┐
  │                              │
  ▼                              ▼
┌──────────────┐        ┌────────────────────┐
│ User Service │        │Transaction Service │
│    :8081     │        │      :8082         │
│              │        │  publishes events  │
│ - Register   │        │  to Kafka ──────►  Kafka Topic: transactions
│ - Login/JWT  │        └────────────────────┘
│ - Logout     │                              │
└──────────────┘                              ▼
                                  ┌───────────────────────┐
                                  │ Fraud Detection Svc   │
                                  │       :8083           │
                                  │                       │
                                  │  Rule Engine:         │
                                  │  ✓ Velocity Check     │
                                  │  ✓ High Amount Check  │
                                  │  ✓ Blacklist Check    │
                                  │  ✓ Off-Hours Check    │
                                  │                       │
                                  │  Redis ◄──────────────┤
                                  │  (velocity counters,  │
                                  │   blacklists)         │
                                  └──────────┬────────────┘
                                             │
                              publishes to Kafka Topic: fraud-alerts
                                             │
                              ┌──────────────┴──────────────┐
                              ▼                             ▼
                   ┌──────────────────┐         ┌──────────────────┐
                   │Notification Svc  │         │  Audit Service   │
                   │     :8084        │         │     :8085        │
                   │                  │         │                  │
                   │ Logs alerts:     │         │ Persists all     │
                   │ 🚨 BLOCKED       │         │ fraud decisions  │
                   │ ⚠️  REVIEW        │         │ to PostgreSQL    │
                   │ ✅ APPROVED      │         └──────────────────┘
                   └──────────────────┘
```

---

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| **Java 17** | Core language |
| **Spring Boot 3.2** | Microservice framework |
| **Spring Cloud Gateway** | API Gateway & routing |
| **Apache Kafka** | Async event streaming between services |
| **Redis** | Velocity counters, blacklist cache, JWT blacklisting |
| **PostgreSQL** | Persistent storage for users, transactions, audit logs |
| **Docker & Docker Compose** | Local infrastructure setup |
| **Lombok** | Boilerplate reduction |

---

## 📦 Microservices

| Service | Port | Responsibility |
|---|---|---|
| **api-gateway** | 8080 | Route all incoming requests |
| **user-service** | 8081 | Register, login, JWT auth, logout |
| **transaction-service** | 8082 | Initiate transfers, publish Kafka events |
| **fraud-detection-service** | 8083 | Consume events, run rule engine, score transactions |
| **notification-service** | 8084 | Consume fraud alerts, log notifications |
| **audit-service** | 8085 | Consume fraud alerts, persist audit trail |

---

## 🔬 Fraud Detection Rules

| Rule | Trigger | Score Added |
|---|---|---|
| **Velocity Check** | More than 5 transactions in 2 minutes | +40 |
| **High Amount** | Transaction ≥ ₹50,000 | +30 |
| **Blacklisted Account** | Sender/Receiver in Redis blacklist | +60–100 |
| **Off-Hours Transfer** | Transaction between 12AM – 5AM | +20 |

**Decision logic:**
- Score **≥ 80** → ❌ **BLOCKED**
- Score **≥ 50** → ⚠️ **REVIEW**
- Score **< 50** → ✅ **APPROVED**

---

## 🚀 How to Run Locally

### Prerequisites
- Java 17+
- Maven 3.8+
- Docker Desktop

### Step 1 — Start Infrastructure
```bash
cd fraud-detection-system
docker-compose up -d
```

Verify containers are running:
```bash
docker ps
```

You should see: `kafka`, `zookeeper`, `redis`, `postgres` all running.

### Step 2 — Run Each Service

Open **5 separate terminals** and run one service per terminal:

```bash
# Terminal 1 - API Gateway
cd api-gateway
mvn spring-boot:run

# Terminal 2 - User Service
cd user-service
mvn spring-boot:run

# Terminal 3 - Transaction Service
cd transaction-service
mvn spring-boot:run

# Terminal 4 - Fraud Detection Service
cd fraud-detection-service
mvn spring-boot:run

# Terminal 5 - Notification + Audit Services
cd notification-service && mvn spring-boot:run

# Terminal 6
cd audit-service && mvn spring-boot:run
```

### Step 3 — Verify All Services Are Up

```bash
curl http://localhost:8081/api/users/health
curl http://localhost:8082/api/transactions/health
curl http://localhost:8083/api/fraud/health
curl http://localhost:8085/api/audit/health
```

---

## 📬 Postman API Guide

### 1. Register a User
```
POST http://localhost:8080/api/users/register
Content-Type: application/json

{
  "fullName": "Rahul Sharma",
  "email": "rahul@example.com",
  "password": "password123"
}
```

### 2. Login
```
POST http://localhost:8080/api/users/login
Content-Type: application/json

{
  "email": "rahul@example.com",
  "password": "password123"
}
```
→ Save the `token` from response.

### 3. Send a Transaction
```
POST http://localhost:8080/api/transactions/send
Content-Type: application/json

{
  "senderAccountNumber": "ACC1234567890",
  "receiverAccountNumber": "ACC0987654321",
  "amount": 55000,
  "description": "Rent payment"
}
```
→ This triggers Kafka → Fraud Detection → Notification + Audit

### 4. Check Fraud Records
```
GET http://localhost:8080/api/fraud/records
GET http://localhost:8080/api/fraud/records/blocked
GET http://localhost:8080/api/fraud/records/review
```

### 5. Add Account to Blacklist
```
POST http://localhost:8080/api/fraud/blacklist/ACC1234567890
```

### 6. View Audit Logs
```
GET http://localhost:8080/api/audit/logs
GET http://localhost:8080/api/audit/logs/blocked
```

### 7. Logout
```
POST http://localhost:8080/api/users/logout
Authorization: Bearer <your-token>
```

---

## 🔴 Redis Usage in This Project

| Use Case | Redis Structure | TTL |
|---|---|---|
| Transaction velocity tracking | String counter | 2 minutes |
| Account blacklist | Set | Permanent |
| JWT token blacklisting (logout) | String | Token lifetime |

---

## 📊 Kafka Topics

| Topic | Producer | Consumer(s) |
|---|---|---|
| `transactions` | transaction-service | fraud-detection-service |
| `fraud-alerts` | fraud-detection-service | notification-service, audit-service |

---

## 🗄️ Database Schema

**PostgreSQL tables auto-created on startup:**
- `users` — user accounts and balances
- `transactions` — all payment records
- `fraud_records` — fraud scores and decisions
- `audit_logs` — complete audit trail

---

## 💡 Key Design Decisions

**Why Kafka over direct REST calls between services?**
Transaction processing must never slow down due to fraud detection. Kafka decouples them — transactions are accepted instantly and fraud analysis happens asynchronously.

**Why Redis for velocity tracking over PostgreSQL?**
Counting transactions per user in a 2-minute window requires sub-millisecond reads/writes. Redis in-memory operations are ~100x faster than DB queries for this use case.

**Why separate Notification and Audit services?**
Single Responsibility Principle — alerting logic and audit persistence are independent concerns. Either can be updated, scaled, or replaced without affecting the other.

---

## 📁 Project Structure

```
fraud-detection-system/
├── docker-compose.yml
├── api-gateway/
├── user-service/
├── transaction-service/
├── fraud-detection-service/
│   └── rules/
│       ├── VelocityRule.java
│       ├── HighAmountRule.java
│       ├── BlacklistRule.java
│       └── OffHoursRule.java
├── notification-service/
└── audit-service/
```

---

## 🙋 Author

Built as a self-project to demonstrate event-driven microservices architecture with real-world fraud detection patterns.

**Skills demonstrated:** Spring Boot · Apache Kafka · Redis · Microservices · Docker · PostgreSQL · JWT Auth · Event-Driven Architecture
