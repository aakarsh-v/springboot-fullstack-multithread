# ATM Withdrawal — Full-Stack Concurrency Demo

A learning project that simulates **multiple ATM customers withdrawing from bank accounts at the same time**. It shows why **thread safety** matters, how to fix race conditions, and how to build a modern full-stack app around that idea.

**Stack:** Java 17 · Spring Boot 3 · Spring Security · JWT · JPA · MySQL · Flyway · React (Vite)

---

## What this project teaches

| Concept | Where it appears |
|--------|------------------|
| **Multi-threading** | Demo runs 5 `ExecutorService` threads at once |
| **Race conditions** | Two threads reading the same balance without locking |
| **`synchronized`** | Console demo ([`Account.java`](src/main/java/com/atm/Account.java)) |
| **Pessimistic DB lock** | Web API (`PESSIMISTIC_WRITE` on account row) |
| **`@Transactional`** | Each withdrawal = one DB transaction |
| **JWT authentication** | Register/login → Bearer token on API calls |
| **CRUD** | REST resources for users, accounts, withdrawals |
| **Flyway** | Versioned SQL migrations for schema |

---

## Architecture

```mermaid
flowchart LR
    subgraph client [React_5173]
        UI[Dashboard]
    end
    subgraph server [Spring_Boot_8080]
        JWT[JWT_Filter]
        API[REST_Controllers]
        SVC[Services]
    end
    subgraph data [MySQL_3307]
        DB[(atm_db)]
    end
    UI -->|Bearer_JWT| JWT --> API --> SVC --> DB
```

1. **React** sends HTTP requests with `Authorization: Bearer <token>`.
2. **JwtAuthFilter** validates the token and loads the user.
3. **Controllers** call **services** scoped to the logged-in user’s account.
4. **MySQL** stores users, accounts (1 per user), and withdrawal history.

---

## Database schema

| Table | Purpose |
|-------|---------|
| `users` | Login identity, BCrypt password, role (`USER` / `ADMIN`) |
| `accounts` | One row per user — `balance`, FK to `users` |
| `withdrawals` | Each attempt: amount, success, thread name, `started_at` / `finished_at`, execution order |
| `flyway_schema_history` | Migration tracking (automatic) |

Relationships: **User 1 — 1 Account 1 — N Withdrawals**

---

## Project structure

```
src/main/java/com/atm/
├── Account.java              # In-memory (console demo only)
├── ATMWithdrawalDemo.java    # CLI multi-thread demo
├── AccountService.java       # Per-user balance + withdrawals
├── DemoController.java       # Concurrent demo + timeline
├── AuthController.java       # Register / login
├── security/                 # JWT, SecurityConfig
└── ...
src/main/resources/db/migration/
├── V1__init.sql
└── V2__per_user_auth.sql
frontend/src/
├── pages/          Login, Register, Dashboard
├── components/   ThreadTimeline, ConcurrencyExplainer, CRUD tables
├── context/        AuthContext
└── api/            atmClient.js
docker-compose.yml
```

---

## Requirements

- Java 17+
- Maven 3.6+
- Docker (MySQL)
- Node.js 18+

---

## How to run

### 1. Start MySQL

```bash
docker compose up -d
docker compose ps   # wait until healthy
```

### 2. Start backend

```bash
mvn spring-boot:run
```

Flyway applies migrations. Default admin user is created:

- **Username:** `admin`
- **Password:** `admin123`

### 3. Start frontend

```bash
cd frontend
npm install
npm run dev
```

Open **http://localhost:5173** → register a new user or log in as admin.

---

## MySQL Workbench

| Field | Value |
|-------|--------|
| Host | `localhost` |
| Port | **3307** |
| Database | `atm_db` |
| Username | `atm` |
| Password | `atm` |

Example queries:

```sql
SELECT * FROM users;
SELECT * FROM accounts;
SELECT * FROM withdrawals ORDER BY created_at DESC;
```

If tables are missing, ensure Docker is up and Spring Boot has started once (Flyway creates schema).

---

## REST API (authenticated unless noted)

### Auth (public)

| Method | Path | Body |
|--------|------|------|
| POST | `/api/auth/register` | `{ "username", "email", "password" }` |
| POST | `/api/auth/login` | `{ "username", "password" }` |

Response: `{ "token", "username", "role", "userId" }`

### Account

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/accounts/me` | Your balance |
| PUT | `/api/accounts/me` | `{ "balance" }` — users may only set `10000` (reset); ADMIN any valid balance |

### Withdrawals (CRUD)

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/withdrawals` | Your history (ADMIN: all, or `?accountId=`) |
| GET | `/api/withdrawals/{id}` | One record |
| POST | `/api/withdrawals` | `{ "customerName", "amount" }` |
| PUT | `/api/withdrawals/{id}` | `{ "customerName" }` |
| DELETE | `/api/withdrawals/{id}` | Remove record |

### Demo

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/demo/run` | 5 concurrent withdrawals on **your** account; returns `timeline` for UI |

### Users (ADMIN)

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/users` | List all users |
| DELETE | `/api/users/{id}` | Delete user + account |

### Example with curl

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | jq -r .token)

curl -s http://localhost:8080/api/accounts/me \
  -H "Authorization: Bearer $TOKEN"
```

---

## Frontend tour

1. **Register / Login** — JWT stored in `localStorage`.
2. **Balance card** — your account; reset to $10,000.
3. **Concurrency explainer** — race conditions, `synchronized` vs DB lock.
4. **Run demo** — 5 threads; **timeline** shows overlapping execution; **execution order** shows DB serialization.
5. **Withdrawals CRUD** — create, edit customer name, delete records.
6. **Users panel** (admin only) — manage users.

---

## Console demo (no MySQL, no JWT)

```bash
mvn -q compile exec:java
```

Uses in-memory `Account` with `synchronized` — same Alice/Bob/Carol/Dave/Eve scenario.

---

## Configuration

[`application.properties`](src/main/resources/application.properties):

- MySQL: `localhost:3307/atm_db`, user `atm` / `atm`
- JWT secret: `jwt.secret` (change in production)
- Token TTL: `jwt.expiration-ms` (default 24h)

---

## Reset database

```bash
docker compose down -v
docker compose up -d
mvn spring-boot:run
```
