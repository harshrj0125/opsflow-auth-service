# OpsFlow – Auth Service

Auth Service is a core microservice of the OpsFlow platform.  
It is responsible for authentication, token management, and identity validation across all microservices.

---

## 🚀 Tech Stack

- Java 21
- Spring Boot 3
- Spring Security
- PostgreSQL
- Flyway
- JWT (Access & Refresh Tokens)
- Maven

---

## 🏗️ Architecture Role

This service handles:

- User registration
- Secure login
- JWT access token generation
- Refresh token management
- Credential validation for other microservices

In OpsFlow architecture:

Client → API Gateway → Auth Service → Other Microservices

---

## ⚙️ Features Implemented

- Secure user registration
- BCrypt password hashing
- Login with JWT access token
- Refresh token persistence
- Role-based identity creation
- Flyway database migrations
- Centralized exception handling

---

## 🗄️ Database Design

Each microservice owns its own database.

Auth Service schema:

- users_auth
- refresh_tokens
- flyway_schema_history

---

## ▶️ Running the service locally

### 1. Create database

```sql
CREATE DATABASE opsflow_auth;
CREATE USER opsflow WITH ENCRYPTED PASSWORD 'opsflow123';
GRANT ALL PRIVILEGES ON DATABASE opsflow_auth TO opsflow;
