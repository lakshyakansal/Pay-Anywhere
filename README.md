# Pay Anywhere — Global Payments & Financial Operations Platform

A GitHub-ready, sandbox-first fintech application starter with a customer web app and operations console.

**Product name:** Pay Anywhere  
**Architecture:** Java 21 + Spring Boot microservices, React + TypeScript, PostgreSQL, Kafka, Redis, Python/FastAPI fraud scoring, Docker, AWS.

> **Important:** Pay Anywhere is a software demonstration and development platform. It uses simulated balances and simulated transfers. It is not a bank, payment institution, money transmitter, custodian, or live card/UPI/SWIFT network. Do not use it to accept real deposits or move real customer money. Real-money functionality requires licensed banking/payment partners, jurisdiction-specific regulatory authorization, KYC/AML and sanctions controls, independent security reviews, provider certification, and legal advice.

## Product scope

- Customer registration and sign-in
- Wallet/account overview
- Simulated transfers between Pay Anywhere accounts
- Idempotent payment requests
- Double-entry ledger with balanced debit/credit postings
- Python fraud risk scoring before simulated transfer execution
- Kafka payment events
- Redis-backed idempotency cache (PostgreSQL remains the durable record)
- Operations dashboard for payment monitoring
- Audit-friendly transaction records and service health checks

## Architecture

```text
                         ┌───────────────────────────────┐
                         │ React + TypeScript Web Client │
                         │ Customer + Operations Console │
                         └───────────────┬───────────────┘
                                         │ /api/*
                              ┌──────────▼──────────┐
                              │ Nginx API / Web BFF │
                              └───┬────────┬────┬───┘
                                  │        │    │
                     ┌────────────┘        │    └───────────────┐
                     ▼                     ▼                    ▼
             Identity Service       Ledger Service       Payment Service
             Spring Boot            Spring Boot           Spring Boot
             JWT / users             accounts / journal   orchestration
                     │                     │                    │
                     └──────────────┬──────┴───────────┬────────┘
                                    ▼                  ▼
                              PostgreSQL             Redis
                                    ▲                  ▲
                                    │                  │
                                    │            idempotency cache
                                    │
                     Payment Service ───► Python Fraud API
                                    │
                                    └───────────────► Kafka
                                                      payment.events
```

### Service boundaries

| Service | Port | Responsibility |
|---|---:|---|
| Identity | 8081 | Registration, login, JWT, roles |
| Ledger | 8082 | Wallet accounts, balances, double-entry journal |
| Payments | 8083 | Transfer orchestration, idempotency, fraud check, event publication |
| Fraud API | 8090 | Deterministic demo risk scoring |
| Web | 8080 | React customer app and operations dashboard |
| PostgreSQL | 5432 | Durable service data |
| Redis | 6379 | Idempotency acceleration |
| Kafka | 9092 | Payment event stream |

## Repository layout

```text
pay-anywhere/
├── apps/web/                 # React + TypeScript
├── services/
│   ├── identity-service/     # Java 21 / Spring Boot
│   ├── ledger-service/
│   ├── payment-service/
│   └── fraud-service/        # Python / FastAPI
├── infra/
│   ├── nginx/
│   └── terraform/            # AWS starter
├── docs/
├── docker-compose.yml
└── .env.example
```

## Run locally

Requirements: Docker Desktop / Docker Engine with Compose.

```bash
cp .env.example .env
docker compose up --build
```

Open:
- Web app: http://localhost:8080
- Identity API: http://localhost:8081/actuator/health
- Ledger API: http://localhost:8082/actuator/health
- Payment API: http://localhost:8083/actuator/health
- Fraud API docs: http://localhost:8090/docs

Demo flow:
1. Register a user in the web app.
2. Sign in.
3. Create a wallet (if not automatically created by registration, use the Ledger API with your JWT).
4. Use the transfer form to send simulated funds to another user's account.
5. Sign in as an operations user only after assigning the `OPS` role through the local database seed/update procedure documented in `docs/operations.md`.

The first registered user receives `CUSTOMER`. For local demonstration, promote a test user with:
```sql
UPDATE identity.users SET role = 'OPS' WHERE email = 'ops@payanywhere.local';
```
Create that user through the registration UI first.

## API overview

All amounts are integer minor units (e.g. `1250` = 12.50 in a two-decimal demo currency). Currency is an ISO-4217 code string. No floating-point arithmetic is used for money.

### Identity
- `POST /api/identity/auth/register` `{ "email": "...", "password": "...", "fullName": "..." }`
- `POST /api/identity/auth/login` `{ "email": "...", "password": "..." }`
- `GET /api/identity/me` (Bearer token)

### Ledger
- `POST /api/ledger/accounts` `{ "currency": "USD" }`
- `GET /api/ledger/accounts`
- `GET /api/ledger/accounts/{accountId}/balance`

### Payments
- `POST /api/payments/transfers`
  - Header: `Authorization: Bearer <JWT>`
  - Header: `Idempotency-Key: <unique-client-key>`
  - Body: `{ "sourceAccountId": "...", "destinationAccountId": "...", "amountMinor": 2500, "currency": "USD", "memo": "Lunch" }`
- `GET /api/payments/transfers` (customer's transfers; OPS can view all)

### Fraud API
- `POST /score` `{ "customerId": "...", "amountMinor": 120000, "currency": "USD", "newDevice": true }`

## Security model and production hardening

This starter includes BCrypt password hashing, signed JWTs, authenticated APIs, role checks, input validation, parameterized database access through JPA, and idempotent transfer handling. Before any real-money use, add and independently verify:

- OIDC authorization server / managed identity, MFA and phishing-resistant authentication
- KMS/HSM-managed keys, rotation, envelope encryption and secrets manager
- mTLS/service identity, private networking, WAF, API gateway, rate limits and DDoS controls
- Formal threat model, penetration test, SAST/DAST, dependency scanning and SBOM
- Outbox/inbox patterns, consumer deduplication, replay controls and dead-letter queues
- Ledger immutability controls, period close, reconciliation and independent audit
- KYC/AML/sanctions/PEP/adverse-media workflows operated by approved providers
- Data residency, privacy, retention, breach response and jurisdictional compliance
- Disaster recovery, backups, restore tests, RPO/RTO objectives and 24/7 monitoring

## Tests

Run Java tests:
```bash
cd services/identity-service && ./mvnw test
cd ../ledger-service && ./mvnw test
cd ../payment-service && ./mvnw test
```

Run fraud tests:
```bash
cd services/fraud-service
python -m venv .venv && source .venv/bin/activate
pip install -r requirements.txt
pytest
```

Run web:
```bash
cd apps/web
npm install
npm run dev
```

## 60-day implementation roadmap

| Days | Milestone |
|---|---|
| 1–7 | Architecture, repo, CI, identity, JWT, web shell |
| 8–15 | Accounts, ledger, database migrations, balance invariants |
| 16–23 | Transfers, idempotency, Kafka events, customer flows |
| 24–31 | Fraud scoring, operations review queue, model evaluation |
| 32–38 | Merchant profile, payment requests, refunds/disputes (sandbox) |
| 39–45 | Admin controls, audit trail, reconciliation jobs |
| 46–53 | Security hardening, load/failure tests, observability |
| 54–60 | AWS deployment, runbooks, documentation, demo release |

## License

Choose a license after deciding whether you want the repository to be open source or source-available.
