# Published Article - LinkedIn: "Bibliotech: Rethinking College Libraries with Microservices, JWT Security, and Service Discovery"

> Post link (to be published): `https://www.linkedin.com/pulse/bibliotech-rethinking-college-libraries-microservices-jwt-security-tejoc`

[Editable headline: replace name/link above when the article goes live.]

---

## 1. Hook / Why This Matters
Every college library I have seen runs on a paper register, a memory of where the books
are, and the goodwill of the desk clerk. Overdue fines are whatever the clerk remembers
that week, and nobody ever finds out their book is overdue until they are scolded at the
desk.

## 2. The Challenge
We were asked to design a **library management platform** that a college could actually
deploy: multiple services working together, secure, scalable, and demonstrably modern -
not another monolith in sheep's clothing.

## 3. The $100 Word: What Did We Actually Build?
**Bibliotech** - a Service-Oriented Architecture for academic resource circulation. It is
not one program. It is **eight collaborating microservices**:

1. Eureka service discovery (the address book of the system)
2. An API Gateway (the single front door)
3. Auth service (login + JWT)
4. User/Profile service
5. Book inventory service
6. Rental service
7. Fine service
8. Notification service

## 4. The Big Idea 1 - Service Discovery
Services find each other through **Eureka**, not by memorising IP addresses. When I want
to run *two* copies of the book service to share the load, I just start a second instance.
Zero code changes. The system balances automatically. That is the difference between SOA
and a bunch of Spring Boot apps pretending to be a network.

## 5. The Big Idea 2 - One Security Front Door
Every request enters through the gateway. The gateway validates the **JWT** (a signed,
expiring token) and stamps `X-User-Name` / `X-User-Role` headers before forwarding.
Downstream services simply trust those headers - one place to secure eight services.

## 6. The Big Idea 3 - Real Authorisation, Not Just Authentication
A student can borrow books and see *their own* fines. A librarian can manage inventory and
circulation. Only an admin can delete users. And if Alice tries to read Bob's profile or
escalate her own role to admin? **403 Forbidden**, served as a clean JSON error.

## 7. The Big Idea 4 - A Real Business Workflow
- Student borrows -> rental-service calls the book service (stock decreases atomically).
- Duplicate borrow of the same book -> **409 Conflict**.
- Return after the due date -> fine-service computes `lateDays x daily rate` automatically.
- Overdue check runs on a schedule **and** on demand for the demo.
- Every borrow, return and fine triggers a notification.

## 8. The Fine Print: What We Chose and Why
- **Java 21, Spring Boot 3.3.x, Spring Cloud 2023.0.x** - the production-common stack.
- **MySQL per service** - `bibliotech_users`, `bibliotech_books`, `bibliotech_rentals`,
  `bibliotech_fines` - each team owns its data; no shared database entanglements.
- **BCrypt** password hashing: plain-text passwords never touch disk.
- **REST + OpenFeign** for inter-service calls - simple, syncable, demonstrable.

## 9. What I Learned Doing It (honest reflection)
Reading about microservices took a weekend. Making them *behave* - idempotent stock
changes, duplicate-borrow guards, a scheduler that flags overdue rentals, and a gateway
that returns 401s without panicking - took deliberate design and a lot of Postman.

## 10. The Numbers (demo facts)
- 8 services, 8 JARs, 6 databases, 1 gateway, 1 discovery server.
- Requests: register -> login -> borrow -> return -> fine -> notify, all routed through
  one gateway with role checks at every step.
- A full 31-step walkthrough is executed end-to-end for the internal review.

## 11. Next Steps / Roadmap (scope honesty)
- Waitlists and reservation holds for high-demand books
- Online fine payment integration
- Kafka-based async notifications instead of synchronous Feign calls
- CI/CD pipeline with per-service Docker images (already scaffolded via Docker Compose)

## 12. Call to Action / Engagement Question
What does your institution still track on paper? Drop a comment below - I would love to
know which process deserves a microservice next.

## 13. Tags
`#Microservices` `#Java` `#SpringBoot` `#SOA` `#ServiceDiscovery` `#JWT` `#APIGateway`
`#CollegeProjects` `#SoftwareEngineering` `#DesignThinking`

## 14. Companion Material (in this repo)
- `docs/RUBRIC_1_PROBLEM_ANALYSIS.md` - full architecture/rationale
- `docs/DTI_CONCEPTS.md` - Design Thinking mapping
- `postman/Bibliotech.postman_collection.json` - the complete demo suite
- `README.md` - how to run the whole platform

## 15. Screenshot Suggestions (for the post)
- Eureka dashboard showing all 8 registered services
- A 403 response from the role gate
- The Postman collection runner green across all folders
- Docker Compose console with all 10 containers healthy

## 16. Verification Cross-Check vs. Rubric
| Rubric Area | Where the article evidences it |
|---|---|
| Problem Analysis | Sections 2, 7, 8 |
| Microservice Identification + Service Discovery | Sections 3, 4 |
| JWT | Sections 5, 6 |
| API Gateway | Section 5 |
| LinkedIn post itself | this document |
| DTI concepts | Section 9 + `DTI_CONCEPTS.md` |
| MOOC progress | `MOOC_PROGRESS.md` |

To publish: paste sections into a LinkedIn Pulse post, attach the screenshots above, set
visibility `Public` (or `Connections only`), then update the permalink at the top.