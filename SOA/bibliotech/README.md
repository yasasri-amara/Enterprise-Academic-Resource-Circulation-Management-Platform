# BIBLIOTECH — Enterprise Academic Resource & Circulation Management Platform

> **Course:** 24SDCS03A — SOA Programming and Microservices  
> **Use Case:** PS021  
> **Academic Year:** 2026–2027 | Odd Semester  
> **Team:** PS21-S-54-06  
> **Review:** Cluster 2 — Internal Review 1  

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Problem Statement](#problem-statement)
3. [Objectives](#objectives)
4. [Requirements](#requirements)
5. [Architecture](#architecture)
6. [Service Responsibilities](#service-responsibilities)
7. [Technology Stack](#technology-stack)
8. [Database Architecture](#database-architecture)
9. [API Documentation](#api-documentation)
10. [JWT Flow](#jwt-flow)
11. [Gateway Flow](#gateway-flow)
12. [Eureka Flow](#eureka-flow)
13. [Borrow Flow](#borrow-flow)
14. [Return Flow](#return-flow)
15. [Fine Calculation](#fine-calculation)
16. [Notification Flow](#notification-flow)
17. [Load Balancing](#load-balancing)
18. [Docker Deployment](#docker-deployment)
19. [Testing Guide](#testing-guide)
20. [DTI Concepts](#dti-concepts)
21. [Review Deliverables](#review-deliverables)
22. [Future Improvements](#future-improvements)

---

## Project Overview

**Bibliotech** is a cloud-native, microservices-based Enterprise Academic Resource and Circulation Management Platform built using **Java 21**, **Spring Boot 3.3**, and **Spring Cloud**. It digitizes the complete library workflow — from user registration and book cataloging to borrowing, returning, overdue tracking, fine calculation, and notifications — using a fully distributed, independently deployable service architecture.

---

## Problem Statement

Traditional academic libraries face critical operational inefficiencies:

| Problem | Impact |
|---|---|
| Manual book checkout/return records | Prone to errors and data loss |
| No duplicate borrowing prevention | Students can borrow the same book twice |
| No active loan tracking | Cannot determine who has which book |
| Manual overdue detection | Late fees not enforced consistently |
| Manual fine calculation | Inconsistencies in penalty amounts |
| No notifications to borrowers | Students unaware of due dates |
| Centralized monolithic system | Cannot scale independently per function |

Bibliotech solves all of the above with a **microservices-first approach**.

---

## Objectives

- **Decompose** library responsibilities into dedicated, independently deployable microservices
- **Secure** all protected endpoints with JWT-based authentication and RBAC
- **Centralize** routing through an API Gateway with JWT validation
- **Automate** overdue detection, fine calculation, and notifications
- **Enable** horizontal scaling via service discovery and load balancing
- **Maintain** database isolation (no cross-service foreign keys)
- **Demonstrate** industry-grade DTI (Distributed Technologies and Infrastructure) concepts

---

## Requirements

### Functional Requirements

| # | Requirement |
|---|---|
| FR-01 | Users can register with username, password, and role |
| FR-02 | Users can log in and receive a JWT token |
| FR-03 | Users can manage profile information |
| FR-04 | Librarians/Admins can add, edit, delete books |
| FR-05 | Students can browse book inventory |
| FR-06 | Students can borrow available books |
| FR-07 | System prevents duplicate borrowing of the same book |
| FR-08 | Students/Librarians can return borrowed books |
| FR-09 | System automatically calculates fines for late returns |
| FR-10 | System detects overdue rentals via scheduled task |
| FR-11 | System sends notifications for borrow, return, overdue, and fine events |
| FR-12 | Services register with Eureka for service discovery |
| FR-13 | API Gateway routes all external requests |
| FR-14 | Load balancing distributes requests across multiple book-service instances |

### Non-Functional Requirements

| Category | Requirement |
|---|---|
| Security | JWT authentication, BCrypt password hashing, role-based authorization |
| Scalability | Independent horizontal scaling per service |
| Availability | Health checks, service restarts, Eureka heartbeat |
| Maintainability | Clean separation of concerns, service ownership |
| Performance | Service discovery-based load balancing |
| Reliability | Graceful degradation (notification failures don't break borrow/return) |
| Modularity | Database-per-service, no cross-DB foreign keys |

### Actors

| Actor | Permissions |
|---|---|
| **ADMIN** | Manage users, books, view all rentals, fines, notifications |
| **LIBRARIAN** | Manage books, process circulation, view all rentals and fines |
| **STUDENT** | Browse books, borrow/return, view own rentals and notifications |

### Business Rules

```
BR-01: A student cannot borrow the same book if they already have an active rental for it.
BR-02: A book cannot be borrowed if availableCopies == 0.
BR-03: Returning a book increments availableCopies by 1.
BR-04: Late returns generate fines at ₹10/day (configurable).
BR-05: Overdue rentals trigger OVERDUE notifications via Notification Service.
BR-06: All protected APIs require a valid JWT in the Authorization header.
BR-07: Role-based rules restrict who can perform which operations.
```

---

## Architecture

```
                         ┌───────────────────┐
                         │      CLIENT       │
                         │  Web / Postman    │
                         └─────────┬─────────┘
                                   │
                                   ▼
                         ┌───────────────────┐
                         │    API GATEWAY    │
                         │      :8080        │
                         │  JWT + Routing    │
                         └─────────┬─────────┘
                                   │
       ┌──────┬────────┬───────────┼────────────┬────────────┐
       │      │        │           │            │            │
       ▼      ▼        ▼           ▼            ▼            ▼
 ┌────────┐ ┌──────┐ ┌──────┐ ┌────────┐ ┌────────┐ ┌────────────┐
 │  AUTH  │ │ USER │ │ BOOK │ │ RENTAL │ │  FINE  │ │NOTIFICATION│
 │ :8081  │ │:8086 │ │:8082 │ │  :8083 │ │  :8084 │ │   :8087    │
 └────────┘ └──────┘ └──┬───┘ └───┬────┘ └────────┘ └────────────┘
                         │         │
                         │  (LB)   │── OpenFeign ──► Book Service
                         │         │── OpenFeign ──► Fine Service
                         │         └── OpenFeign ──► Notification Service
                         │
                   ┌─────┘
                   │ BOOK instance 2 :8085

                         ┌──────────────────────┐
                         │    EUREKA SERVER     │
                         │       :8761          │
                         │  Service Discovery   │
                         └──────────────────────┘
```

---

## Service Responsibilities

| Service | Port | Responsibility | Database |
|---|---|---|---|
| **Eureka Server** | 8761 | Service discovery and registration | — |
| **API Gateway** | 8080 | Single entry point, JWT validation, routing, load balancing | — |
| **Auth Service** | 8081 | Registration, login, JWT generation, BCrypt | `bibliotech_auth` |
| **User Service** | 8086 | User profile CRUD, profile information management | `bibliotech_users` |
| **Book Service** | 8082/8085 | Book inventory, borrow/return copy management | `bibliotech_books` |
| **Rental Service** | 8083 | Loan lifecycle, duplicate prevention, overdue detection | `bibliotech_rentals` |
| **Fine Service** | 8084 | Fine calculation and recording | `bibliotech_fines` |
| **Notification Service** | 8087 | Notification creation, storage, and delivery | `bibliotech_notifications` |

---

## Technology Stack

```
Java 21
Spring Boot 3.3.5
Spring Cloud 2023.0.3
Spring Security 6
Spring Data JPA
Spring Cloud Gateway
Netflix Eureka (Client + Server)
Spring Cloud OpenFeign
Spring Cloud LoadBalancer
JJWT 0.12.6 (JWT generation/validation)
BCryptPasswordEncoder (password hashing)
MySQL 8.0
Maven
Docker & Docker Compose
Postman (API testing)
```

---

## Database Architecture

Each service owns its own isolated database schema. No cross-service foreign keys exist.

```
auth_db          → users (id, username, password_hash, role)
user_db          → user_profiles (id, user_id, full_name, email, phone, department, ...)
book_db          → books (id, isbn, title, author, category, total_copies, available_copies)
rental_db        → rentals (id, user_id, book_id, issue_date, due_date, return_date, status)
fine_db          → fines (id, rental_id, late_days, fine_amount, created_at)
notification_db  → notifications (id, user_id, type, message, status, created_at)
```

> **Key principle:** `rental.bookId` is just a reference identifier. Rental Service fetches book data through the Book Service API — never through a shared database.

---

## API Documentation

### Auth Service (`/auth/**`)

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/auth/register` | Register new user | Public |
| POST | `/auth/login` | Login, receive JWT | Public |
| GET | `/auth/me` | Get current user info | JWT |
| GET | `/auth/users` | List all users | ADMIN |

**Register Request:**
```json
{ "username": "student01", "password": "password123", "role": "STUDENT" }
```

**Login Response:**
```json
{ "token": "eyJ...", "username": "student01", "role": "STUDENT" }
```

---

### User Service (`/users/**`)

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/users` | Create user profile | JWT |
| GET | `/users` | List all profiles | ADMIN/LIBRARIAN |
| GET | `/users/{id}` | Get profile by ID | JWT |
| GET | `/users/{id}/profile` | Get detailed profile | JWT |
| GET | `/users/by-username/{userId}` | Get by username | JWT |
| PUT | `/users/{id}` | Update profile | JWT |
| DELETE | `/users/{id}` | Delete profile | ADMIN |

---

### Book Service (`/books/**`)

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/books` | Create book | ADMIN/LIBRARIAN |
| GET | `/books` | List all books | JWT |
| GET | `/books/{id}` | Get book by ID | JWT |
| PUT | `/books/{id}` | Update book | ADMIN/LIBRARIAN |
| DELETE | `/books/{id}` | Delete book | ADMIN/LIBRARIAN |
| PUT | `/books/{id}/borrow` | Decrement availableCopies | Internal |
| PUT | `/books/{id}/return` | Increment availableCopies | Internal |

---

### Rental Service (`/rentals/**`)

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/rentals/borrow` | Borrow a book | JWT (STUDENT/LIBRARIAN) |
| POST | `/rentals/return/{rentalId}` | Return a book | JWT |
| GET | `/rentals/{id}` | Get rental by ID | JWT |
| GET | `/rentals/user/{userId}` | Get user's rentals | JWT |
| GET | `/rentals/active` | Get active rentals | ADMIN/LIBRARIAN |
| GET | `/rentals` | List all rentals | ADMIN/LIBRARIAN |
| POST | `/rentals/overdue/check` | Trigger overdue scan | ADMIN/LIBRARIAN |

**Borrow Request:**
```json
{ "bookId": 1, "dueDays": 14 }
```

---

### Fine Service (`/fines/**`)

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/fines/calculate` | Calculate fine (no save) | JWT |
| POST | `/fines/record` | Calculate and save fine | Internal |
| GET | `/fines/{rentalId}` | Get fine by rental ID | JWT |
| GET | `/fines` | List all fines | ADMIN/LIBRARIAN |

---

### Notification Service (`/notifications/**`)

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/notifications` | Create/send notification | Internal/JWT |
| GET | `/notifications` | List all notifications | ADMIN/LIBRARIAN |
| GET | `/notifications/{id}` | Get notification | JWT |
| GET | `/notifications/user/{userId}` | Get user's notifications | JWT |

---

## JWT Flow

```
1. Client sends POST /auth/register → credentials stored (BCrypt hashed)
2. Client sends POST /auth/login → Auth Service validates credentials
3. Auth Service generates JWT with claims:
   - sub: username
   - role: STUDENT | LIBRARIAN | ADMIN
   - iat: issuedAt
   - exp: expiration (24 hours)
4. Client receives JWT token
5. Client sends subsequent requests with:
   Authorization: Bearer <token>
6. API Gateway validates JWT in JwtAuthGlobalFilter
7. If valid → extract username + role → forward as X-User-Name, X-User-Role headers
8. If invalid/expired → return 401 Unauthorized
9. If role insufficient → return 403 Forbidden
```

---

## Gateway Flow

```
Client Request
    │
    ▼
API Gateway (:8080)
    │
    ├─ JwtAuthGlobalFilter
    │       │
    │       ├─ Public path? (/auth/register, /auth/login) → pass through
    │       │
    │       ├─ Missing Authorization header? → 401 Unauthorized
    │       │
    │       ├─ Invalid/expired JWT? → 401 Unauthorized
    │       │
    │       └─ Insufficient role? → 403 Forbidden
    │
    ├─ Spring Cloud LoadBalancer (via Eureka)
    │
    └─ Route to target service via lb:// URI
```

**Route Table:**

| Path | Target Service |
|---|---|
| `/auth/**` | AUTH-SERVICE |
| `/users/**` | USER-SERVICE |
| `/books/**` | BOOK-SERVICE |
| `/rentals/**` | RENTAL-SERVICE |
| `/fines/**` | FINE-SERVICE |
| `/notifications/**` | NOTIFICATION-SERVICE |

---

## Eureka Flow

```
On startup, each service:
  1. Reads spring.application.name
  2. Registers with Eureka Server (:8761)
  3. Sends heartbeats every 30 seconds

API Gateway:
  - Uses Eureka to resolve lb://service-name → actual instance IP:port
  - Automatically picks available instances

Rental Service (OpenFeign):
  - @FeignClient(name = "book-service") → resolved via Eureka
  - @FeignClient(name = "fine-service") → resolved via Eureka
  - @FeignClient(name = "notification-service") → resolved via Eureka
```

---

## Borrow Flow

```
Client → POST /rentals/borrow (with JWT)
    │
    ▼
API Gateway → JWT validation → X-User-Name header
    │
    ▼
Rental Service
    │
    ├─ Check: is user authenticated? (X-User-Name present)
    │
    ├─ Feign → Book Service: GET /books/{bookId}
    │         → Book exists? If NO → 404 Not Found
    │
    ├─ Check: does user have active rental for this book?
    │         → YES → 409 Conflict (duplicate borrowing prevention)
    │
    ├─ Feign → Book Service: PUT /books/{bookId}/borrow
    │         → availableCopies > 0? If NO → 409 Conflict
    │         → availableCopies--
    │
    ├─ Create Rental record (status = BORROWED)
    │
    ├─ Feign → Notification Service: POST /notifications
    │         → type: BORROW_CONFIRMATION
    │
    └─ Return 201 Created with RentalResponse
```

---

## Return Flow

```
Client → POST /rentals/return/{rentalId} (with JWT)
    │
    ▼
API Gateway → JWT validation
    │
    ▼
Rental Service
    │
    ├─ Find rental by ID → Not found? 404
    │
    ├─ Already RETURNED? → 409 Conflict
    │
    ├─ Feign → Fine Service: POST /fines/record
    │         → Calculate lateDays = returnDate - dueDate
    │         → If late: fineAmount = lateDays × ₹10
    │
    ├─ Feign → Book Service: PUT /books/{bookId}/return
    │         → availableCopies++
    │
    ├─ Update Rental: status = RETURNED, returnDate = today
    │
    ├─ Feign → Notification Service: POST /notifications
    │         → type: RETURN_CONFIRMATION
    │         → If fine > 0: type: FINE
    │
    └─ Return ReturnResponse with fine details
```

---

## Fine Calculation

```
Given:
  dueDate    = 2026-09-20
  returnDate = 2026-09-25

Calculation:
  lateDays   = 25 - 20 = 5 days
  dailyFine  = ₹10 (configurable via DAILY_FINE env var)
  fineAmount = 5 × ₹10 = ₹50

If returnDate <= dueDate:
  lateDays   = 0
  fineAmount = ₹0
```

---

## Notification Flow

```
Rental Service triggers notifications by calling Notification Service via OpenFeign.

Event Types:
┌─────────────────────┬──────────────────────────────────────────────┐
│ BORROW_CONFIRMATION │ On successful book borrow                    │
│ RETURN_CONFIRMATION │ On successful book return                    │
│ FINE                │ When a fine amount > 0 is recorded           │
│ OVERDUE             │ When scheduled task detects overdue rental   │
└─────────────────────┴──────────────────────────────────────────────┘

Storage: Notification Service saves to notifications table + logs to console.
Retrieval: GET /notifications/user/{userId} → view all notifications for a user.
```

---

## Load Balancing

Two instances of `book-service` are deployed (ports 8082 and 8085), both registered with Eureka.

Spring Cloud LoadBalancer (used by API Gateway and Feign clients) distributes requests in round-robin across both instances.

**To verify:**
1. Open Eureka Dashboard: http://localhost:8761
2. Look for `BOOK-SERVICE` → two instances listed
3. Send multiple `GET /books` requests through the gateway
4. Observe logs show requests handled by both instances alternately

---

## Docker Deployment

### Prerequisites
- Docker Desktop installed and running
- Docker Compose v2+

### Quick Start

```bash
# Navigate to project root
cd bibliotech

# Build and start all services
docker compose up --build

# Or run in background
docker compose up --build -d
```

### Service Ports (after docker compose up)

| Service | Port |
|---|---|
| Eureka Dashboard | http://localhost:8761 |
| API Gateway | http://localhost:8080 |
| Auth Service | http://localhost:8081 |
| Book Service | http://localhost:8082 |
| Rental Service | http://localhost:8083 |
| Fine Service | http://localhost:8084 |
| Book Service (2nd) | http://localhost:8085 |
| User Service | http://localhost:8086 |
| Notification Service | http://localhost:8087 |
| MySQL | localhost:3306 |

### Environment Variables

| Variable | Default | Description |
|---|---|---|
| `MYSQL_PASSWORD` | `bibliotech123` | MySQL root password |
| `JWT_SECRET` | `bibliotech-super-secret-key-for-hs256-signing-2026` | JWT signing key |
| `DAILY_FINE` | `10` | Daily fine amount in ₹ |
| `RENTAL_DUE_DAYS` | `14` | Default loan period in days |

### Running Locally (without Docker)

```bash
# 1. Start MySQL (must be running on port 3306)
# 2. Start services in order:

cd eureka-server  && mvn spring-boot:run &
cd auth-service   && mvn spring-boot:run &
cd user-service   && mvn spring-boot:run &
cd book-service   && mvn spring-boot:run &
cd rental-service && mvn spring-boot:run &
cd fine-service   && mvn spring-boot:run &
cd notification-service && mvn spring-boot:run &
cd api-gateway    && mvn spring-boot:run &
```

---

## Testing Guide

### Postman Collection Flow

#### 1. Register Users
```
POST http://localhost:8080/auth/register
{ "username": "admin01", "password": "Admin@123", "role": "ADMIN" }

POST http://localhost:8080/auth/register
{ "username": "librarian01", "password": "Lib@123", "role": "LIBRARIAN" }

POST http://localhost:8080/auth/register
{ "username": "student01", "password": "Student@123", "role": "STUDENT" }
```

#### 2. Login & Get JWT
```
POST http://localhost:8080/auth/login
{ "username": "student01", "password": "Student@123" }
// → Copy the "token" value
```

#### 3. Create User Profile
```
POST http://localhost:8080/users
Authorization: Bearer <token>
{
  "userId": "student01",
  "fullName": "Ravi Kumar",
  "email": "ravi@college.edu",
  "phone": "9876543210",
  "department": "Computer Science",
  "studentId": "CS2024001",
  "role": "STUDENT",
  "yearOfStudy": 3
}
```

#### 4. Create Books (use librarian token)
```
POST http://localhost:8080/books
Authorization: Bearer <librarian-token>
{
  "isbn": "978-0-13-468599-1",
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "category": "Software Engineering",
  "totalCopies": 5,
  "availableCopies": 5
}
```

#### 5. Borrow Book
```
POST http://localhost:8080/rentals/borrow
Authorization: Bearer <student-token>
{ "bookId": 1, "dueDays": 7 }
```

#### 6. Try Duplicate Borrow (should return 409)
```
POST http://localhost:8080/rentals/borrow
Authorization: Bearer <student-token>
{ "bookId": 1 }
// Expected: 409 Conflict
```

#### 7. Return Book
```
POST http://localhost:8080/rentals/return/1
Authorization: Bearer <student-token>
// Returns: rental details + fine (if any)
```

#### 8. View Notifications
```
GET http://localhost:8080/notifications/user/student01
Authorization: Bearer <student-token>
```

#### 9. Access Without Token (should return 401)
```
GET http://localhost:8080/books
// Expected: 401 Unauthorized
```

#### 10. Student accessing admin route (should return 403)
```
GET http://localhost:8080/auth/users
Authorization: Bearer <student-token>
// Expected: 403 Forbidden
```

---

## DTI Concepts

| Concept | Implementation in Bibliotech | Benefit |
|---|---|---|
| **Distributed Systems** | 8 independently deployed services | Eliminates single point of failure |
| **Microservices Architecture** | Each domain owns its service and database | Independent development and deployment |
| **Service Discovery** | Netflix Eureka at :8761 | Dynamic registration, no hardcoded URLs |
| **API Gateway Pattern** | Spring Cloud Gateway at :8080 | Single entry point, centralized security |
| **JWT Security** | JJWT library, HS256 signing | Stateless, scalable authentication |
| **Role-Based Access Control** | ADMIN, LIBRARIAN, STUDENT roles | Fine-grained authorization |
| **REST APIs** | All service communication via HTTP/JSON | Interoperability, standard protocols |
| **Inter-Service Communication** | OpenFeign clients (Rental→Book, Fine, Notification) | Declarative, type-safe HTTP calls |
| **Load Balancing** | Spring Cloud LoadBalancer, 2 Book Service instances | Horizontal scalability, fault tolerance |
| **Database-per-Service** | 6 isolated MySQL schemas | Loose coupling, independent data evolution |
| **Fault Isolation** | Notification failures don't break borrow/return | Resilient system design |
| **Automation** | Scheduled overdue detection (@Scheduled) | Reduces manual intervention |
| **Containerization** | Docker + Docker Compose | Consistent deployment across environments |

### Innovations

| Innovation | Description |
|---|---|
| Duplicate Borrowing Prevention | Atomic check-and-borrow prevents race condition |
| Automated Fine Calculation | Configurable daily rate via environment variable |
| Automated Overdue Detection | Scheduled cron job with configurable schedule |
| Dedicated Notification Service | Fully decoupled notification domain |
| Graceful Notification Failure | Borrow/return succeeds even if notification service is down |
| Second Book Service Instance | Live load balancing demonstration |
| Database-per-Service isolation | Complete domain ownership |

---

## Review Deliverables

| Artefact | Location |
|---|---|
| Problem Analysis / architecture rationale | `docs/RUBRIC_1_PROBLEM_ANALYSIS.md` |
| Design Thinking & Innovation mapping | `docs/DTI_CONCEPTS.md` |
| LinkedIn article (full text) | `docs/LINKEDIN_ARTICLE.md` |
| MOOC progress tracking | `docs/MOOC_PROGRESS.md` |
| Postman test suite (full demo flow) | `postman/Bibliotech.postman_collection.json` |
| Local env template | `.env.example` |
| Docker orchestration | `docker-compose.yml` |

---

## Future Improvements

1. **Email/SMS Notifications** — Integrate Spring Mail or Twilio for real notifications
2. **Circuit Breaker** — Add Resilience4j for fault tolerance in Feign calls
3. **Distributed Tracing** — Integrate Zipkin/Jaeger for request tracing
4. **Config Server** — Centralized configuration management
5. **Redis Cache** — Cache book inventory for faster availability checks
6. **OAuth2/OIDC** — Upgrade to OAuth2 resource server for enterprise SSO
7. **Event-Driven Notifications** — Replace Feign with Apache Kafka for async notifications
8. **Kubernetes Deployment** — Migrate from Docker Compose to K8s for production
9. **API Rate Limiting** — Add rate limiting in the API Gateway
10. **Audit Logging** — Log all state-changing operations for compliance

---

## Team

**Team:** PS21-S-54-06  
**Course:** 24SDCS03A — SOA Programming and Microservices  
**Academic Year:** 2026–2027 | Odd Semester
