# Cluster 2 - Internal Review 1: Problem Analysis (Architecture Decisions)

## 1. Business Problem

Academic institutions (colleges, universities, coaching centres) still operate physical
libraries with manual issue/return registers, printed fine slips and in-person notices.
The problems are:

1. **Book tracking is manual** - titles go missing, copies are double-issued, and "we have
   that book" is a guess.
2. **Fines are discretionary** - overdue fines are whatever the clerk remembers, and no
   central record exists to dispute them.
3. **Student communication is ad hoc** - nobody is told their book is overdue or that a
   fine was applied.
4. **No role separation** - a student (or the library intern) can reach admin screens,
   which is both a security and a governance problem.
5. **The library is a monolith in its head** - even when a "library system" exists, the
   inventory, loans, fines and users are tangled into one unmaintainable application.

## 2. Why Microservices?

A microservice architecture splits the library system by **business capability**, so each
team/component owns its own data and evolves independently:

| Capability | Service | Owns (data + rules) |
|---|---|---|
| Credentials & JWT | `auth-service` | users table, login, token issuance |
| Profile records | `user-service` | user profile rows, profile CRUD policies |
| Book inventory & stock | `book-service` | books + available-copy counters |
| Loan lifecycle | `rental-service` | borrow return overdue state machine |
| Monetary discipline | `fine-service` | per-rental fine records & calculation |
| Outbound communication | `notification-service` | notice history |

Each service has its **own MySQL schema** (`bibliotech_auth`, `bibliotech_users`,
`bibliotech_books`, `bibliotech_rentals`, `bibliotech_fines`, `bibliotech_notifications`)
- data ownership is never shared.

## 3. Architectural Decisions

### 3.1 Service Discovery - Eureka
- Every service registers with Eureka on port `8761` and discovers peers by logical name
  (`eureka-server` exposes the dashboard `http://localhost:8761`).
- Rental-service calls books/fines/notifications via **OpenFeign + Spring Cloud LoadBalancer**
  using only the service logical name (no IP/port hard-coding), so replicating
  `book-service` produces automatic load balancing.

### 3.2 API Gateway - Single Entry Point
- `api-gateway` on `:8080` exposes `lb://` routes for all six business services.
- Public routes only: `POST /auth/register`, `POST /auth/login`.
- The gateway **validates the JWT** for every other request and injects
  `X-User-Name` / `X-User-Role` headers, so downstream services never re-parse tokens.

### 3.3 Authentication - JWT (HS256)
- `auth-service` issues an HS256-signed JWT (secret `JWT_SECRET`, expiry `JWT_EXPIRATION_MS`).
- BCrypt password hashing at registration; login compares hashes - plain text never stored.
- Bad/expired/missing tokens: gateway + auth-service both return clean `401` JSON bodies.

### 3.4 Authorisation - RBAC with ownership checks
- Roles: `ADMIN`, `LIBRARIAN`, `STUDENT`.
- Users may only read/update **their own** profile unless staff.
- Students cannot escalate their own role to ADMIN/LIBRARIAN.
- Book writes, rental listing, fine reading and notification listing are staff-only.
- Enforced in each controller/service via a shared `UserContext` helper reading the
  gateway-injected headers (defence in depth: services are also protected if bypassed).

### 3.5 Business Rules Realised
- Duplicate active borrow of the same book by same user -> `409 Conflict`.
- Borrow of a book with 0 available copies -> `409 Conflict` (stock decrements/increments atomically).
- Return after due date calls fine-service which computes `lateDays x dailyRate` (Ps. 10/day).
- Overdue detection is scheduled (cron `0 0 2 * * *`) AND manually triggerable
  (`POST /rentals/overdue/check`) for demonstration.

### 3.6 Resilience & Error Model
- Consistent JSON error envelope everywhere: `{ timestamp, status, error, message, path }`.
- `400` malformed body / type mismatch, `401` unauthenticated, `403` role denied,
  `404` not found, `409` business conflicts, `500` without leaking internals.

## 4. Trade-off Analysis

| Approach | Chosen? | Why / why not |
|---|---|---|
| Monolith | No | single failure domain, no independent scaling of the book catalog vs. loan load |
| Microservices (chosen) | Yes | independent data & deploy, per-service scale, matches rubric requirement |
| REST over messaging queue | Yes (REST) | simpler for demo; notification via synchronous Feign call avoids extra infra (Kafka) |
| Passwords as plain text | No | BCrypt at rest |
| Every service parsing JWT | No | gateway is the single token validator; services trust injected headers |
| Hard-coded peer URLs | No | Eureka + logical names; enables the two-instance book load-balancing demo |

## 5. Result

Six independently deployable services, a single gateway front door, central service
discovery, JWT-secured fine-grained authorisation, and a load-balanced book catalog -
delivered with Docker Compose for one-command start and Postman collections for the
exam demonstration.