# Employee Management System (EMS)

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.10-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Docker-Enabled-blue.svg)](https://www.docker.com/)
[![Coverage](https://img.shields.io/badge/Coverage-90%25-brightgreen.svg)](target/site/jacoco/index.html)

An Employee Management System built with Spring Boot, featuring event-driven architecture via RabbitMQ for async notifications and Hibernate soft deletes for data integrity. Secured by role-based access and Docker-ready, it ensures scalability through efficient pagination and caching, validated by comprehensive automated testing for reliability. ​
---

## 📑 Table of Contents

- [Introduction](#-introduction)
- [Features & Highlights](#-features--highlights)
- [Setup Instructions](#-setup-instructions)
- [Docker Configuration](#-docker-configuration)
- [API Documentation](#-api-documentation)
- [Architecture Overview](#-architecture-overview)
- [Testing & Coverage](#-testing--coverage)
- [Design Decisions & Assumptions](#-design-decisions--assumptions)
- [Troubleshooting](#-troubleshooting)

---

## 🚀 Introduction

This Application is a robust, clean-architecture Spring Boot service designed to manage employees, departments, and leave requests. It goes beyond basic CRUD by integrating enterprise-grade features:

*   **Asynchronous Processing**: Using RabbitMQ for decoupled notifications.
*   **High Performance**: Redis caching for read-heavy operations.
*   **Scalable Notifications**: Strategy pattern implementation for Email/SMS/Push channels.
*   **Security**: Role-based access control with audited data changes (CreatedBy/UpdatedBy).
*   **Production Ready**: 2-stage Docker builds, Actuator monitoring, and extensive testing.

---

## ✨ Features & Highlights

### Core Modules
- ✅ **Employee Management**: Advanced CRUD (Pagination, Sorting, Filtering).
- ✅ **Department Management**: Organizational hierarchy.
- ✅ **Leave Request System**: Employee submission and Admin approval workflow.

### Advanced Technical Features
1.  **Redis Caching**: Optimized endpoints for Departments and Employee lookups.
2.  **2-Phase Docker Build**: Efficient, small-footprint container images used in production.
3.  **Swagger UI**: Integrated OpenAPI 3.0 documentation.
4.  **Secure Actuator**: Monitoring endpoints (Health, Metrics) protected by Spring Security.
5.  **Scalable Notifications**: Implemented using **Strategy & Factory** patterns to easily add SMS/Push support.
6.  **JPA Auditing**: Automatic tracking of `createdBy`, `updatedBy`, `createdAt`, `updatedAt`.
7.  **Bash Automation**: Custom `test-api-with-notifications.sh` script for end-to-end verification.

---

## 🛠 Setup Instructions

### Prerequisites
- **Java 21+**
- **Maven 3.9+**
- **Docker & Docker Compose**

### Environment Configuration
Create a `.env` file in the root directory using `.env.example` (or use default values):

```properties
# .env Example
DB_NAME=ems_db
DB_USERNAME=postgres
DB_PASSWORD=postgres

RABBITMQ_USERNAME=guest
RABBITMQ_PASSWORD=guest
```

### Quick Start (Local)

1.  **Start dependencies:**
    ```bash
    docker-compose up -d postgres rabbitmq redis
    ```
2.  **Build and Run:**
    ```bash
    mvn clean install
    mvn spring-boot:run
    ```

---

## 🐳 Docker Configuration

We use specialized **2-Stage Docker Builds** to keep the final image size small and secure.

### Build & Run Full Stack
```bash
# Builds the JAR in stage 1, runs in minimal JRE in stage 2
docker-compose up --build -d
```

### Verify Deployment
```bash
docker-compose ps
# Should show: app, postgres, rabbitmq, redis
```

---

## 📚 API Documentation

### Interactive Swagger UI
👉 **[Open Swagger UI](http://localhost:8080/swagger-ui/index.html)**

### Comprehensive Guide
👉 **[Read API_EXAMPLES.md](API_EXAMPLES.md)** for detailed cURL requests and JSON responses.

### Postman Collection
Import the collection for easy testing:
`POSTMAN_COLLECTION.json` (Located in project root)

---

## 🏗 Architecture Overview

```mermaid
graph TB
    Client[Client Clients] -->|REST| Controller
    Controller --> Service
    Service -->|Read/Write| Repository
    Repository --> |Cache Hit/Miss| Redis
    Redis --> |Cached Value/ No Value| Repository
    Service -->|Publish| RabbitMQ

    
    subgraph "Async Processing"
        RabbitMQ -->|Consume| Consumer[Notification Listener]
        Consumer -->|Strategy| Channels[Email / SMS Adapter]
    end
    
    Repository -->|Persist| PostgreSQL
```

### Key Components
*   **Security Layer**: Authenticatication via Basic Auth (BCrypt). Actuator endpoints secured.
*   **Notification Design**: Open-closed principle applied. Adding "Slack" notification requires NO code change in the service layer.
*   **Auditing**: `AuditorAwareImpl` provides current user context to Repositories.

---

## 🧪 Testing & Coverage

### 1. Automated Test Script
Included a robust bash script that simulates a full user journey: creates employees, triggers notifications, submits leaves, and checks logs.

```bash
# Make executable
chmod +x test-api-with-notifications.sh

# Run full suite
./test-api-with-notifications.sh
```

### 2. Unit & Integration Tests
Run the standard Maven test suite:
```bash
mvn clean test
```

### 3. Coverage Report
Generate and view the JaCoCo coverage report (Target: 90%+):

```bash
# Generate Report
mvn jacoco:report

# One-Liner to Print Coverage in Console
mvn clean test && awk -F, 'NR>1 {im+=$4; ic+=$5; bm+=$6; bc+=$7} END { printf "Overall Instruction Coverage: %.2f%% | Overall Branch Coverage: %.2f%%\n", (ic+im>0 ? (ic/(ic+im))*100 : 0), (bc+bm>0 ? (bc/(bc+bm))*100 : 0) }' target/site/jacoco/jacoco.csv

# Open Detailed HTML Report
open target/site/jacoco/index.html
```

---

## 💡 Design Decisions & Assumptions

1.  **Soft Delete**: Data is never deleted. `deleted=true` flag is used.
2.  **Idempotency**: Notification events are designed to be idempotent where possible.
3.  **Assumptions**:
    *   Email sending is simulated (logged to console).
    *   Admin user (`admin/admin123`) is bootstrapped at startup.

---

## 🐛 Troubleshooting

*   **RabbitMQ Connection Refused?**: Ensure container is healthy `docker-compose logs rabbitmq`.
*   **Logs too verbose?**: We have tuned `application.yml` to reduce Hibernate/Security noise.
*   **Test Failures?**: Ensure port 8080 is free before running the bash script.

---

## ⚠️ Removed/Changed from Default
- **SQL Logging**: Disabled by default in `application.yml` for cleaner logs.
- **Auto DDL**: Hibernate DDL set to `validate`. Schema initialized via `schema.sql`.

---
