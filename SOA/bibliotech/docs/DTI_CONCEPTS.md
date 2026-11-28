# DTI (Design Thinking & Innovation) - Concepts Mapped to the Bibliotech Implementation

This document maps the DTI concepts we studied to specific design decisions and
implementation artefacts in the Bibliotech project. Each entry follows:
**Concept -> How we implemented it -> Benefit observed/claimed.**

---

## 1. User-Centred Design (Empathy)

- **Concept:** Solve for the real end-users - students, librarians, administrators - not
  for the convenience of the developer.
- **Implementation:** Personas drove the three-role model (`ADMIN`, `LIBRARIAN`,
  `STUDENT`). The student journey (search -> borrow -> be reminded -> return -> see fine)
  was mapped end-to-end before code was written (see `docs/RUBRIC_1_PROBLEM_ANALYSIS.md`).
- **Benefit:** Features map 1:1 to a real person's steps; no unused "admin-only" feature
  clutters the student interface.

## 2. Problem Definition / 5 Whys

- **Concept:** Define the problem crisply before jumping to solutions.
- **Implementation:** "Why is the book over-duplicated? Because issue/return is manual.
  Why manual? No central inventory. Why no central inventory? Library data lives in
  spreadsheets and instincts. Why spreadsheets? No affordable digital system. Why no
  system? Legacy software is expensive and monolithic." Root cause: no scalable digital
  platform owned per capability.
- **Benefit:** Justifies the microservice split by capability instead of one big app.

## 3. Prototyping & Iterative Feedback

- **Concept:** Build cheap prototypes, show users, refine.
- **Implementation:** The failing-tests-first cycle - each role rule was prototyped as a
  Postman request (403 tests) and refined until the full 31-step demo passes. The
  duplicate-borrow `409`, role-escalation `403`, and bad-JSON `400` cases are recorded
  prototypes of edge experiences.
- **Benefit:** Edge cases (not just happy path) are explicitly demonstrated to examiners.

## 4. Ideation & MoSCoW Prioritisation

- **Concept:** Generate many ideas, then rank Must / Should / Could / Won't.
- **Implementation:** Must = auth, books, rentals, fines; Should = notifications and
  profile; Could = overdue scheduler; Won't = waitlists, reservations, fine payment
  gateway in v1.
- **Benefit:** Scope stayed inside the cluster rubric while every required rubric area got
  real depth (Discovery, JWT, Gateway).

## 5. Aesthetics of Use / Simplicity

- **Concept:** The most elegant engineering is the simplest that works.
- **Implementation:** Services trust two gateway-injected headers (`X-User-Name`,
  `X-User-Role`) instead of each service re-implementing JWT parsing - one token
  validator, one place to enforce security.
- **Benefit:** 8 services with one shared security contract = less code, fewer bugs, easy
  to explain in the viva.

## 6. Cross-Functional Collaboration (SOA as a Team)

- **Concept:** Different experts own different slices; interfaces (contracts) are the
  key.
- **Implementation:** Feign DTOs (`NotificationRequest`, `FineCalculateRequest`,
  `BookDto`) ARE the contracts between rental-service and the other services, managed as
  records in each consumer service.
- **Benefit:** Teams can change internally without breaking the consumer contract.

## 7. Iterative Delivery / MVP

- **Concept:** Delight users with a useful core first (circulation loop), then enrich.
- **Implementation:** V1 core = register/login -> borrow -> return -> fine. V2 = overdue
  scheduler + notifications. V3 = load-balanced book service (two instances).
- **Benefit:** Every cluster review sees a demonstrably working piece, not a
  half-finished monolith.

## 8. Ethical Design & Data Anonymity

- **Concept:** Design for accountability and least privilege.
- **Implementation:** Students cannot read other users, cannot list all rentals or fines,
  cannot delete or escalate. Passwords are BCrypt-hashed; errors do not leak stack traces.
- **Benefit:** "Can the student see another student's fine?" -> no. This is our
  data-governance story for the rubric.

## 9. Failure Is Data (Resilience Thinking)

- **Concept:** Assume parts will fail; respond gracefully.
- **Implementation:** Global exception handlers return structured JSON for validation,
  type-mismatch, missing body, conflicts and 404s; Feign failures surface `503`; Eureka
  healthchecks gate the Docker Compose startup order.
- **Benefit:** A clean error envelope makes the demo robust to mistakes and answerable in
  the viva ("what happens if I pass 'abc' as book id?" -> 400, reproducible).

## 10. Observability-as-a-Feature (Innovation)

- **Concept:** Make the system's own operation visible.
- **Implementation:** Eureka dashboard (registered instances per service) plus
  `/actuator/health` per service; the second book instance is visible as a distinct
  instance in Eureka, proving load balancing live.
- **Benefit:** Examiners can literally see the load-balanced rack on the Eureka screen.

## 11. Service-Oriented Mindset (the SOA leap)

- **Concept:** Loose coupling, shared contract, discoverability, autonomy.
- **Implementation:** Eureka registers all 8 services; `lb://` gateway routes; Feign
  discovery of peers. No service knows another's IP.
- **Benefit:** Adding `book-service-2` requires zero code change anywhere - the true mark
  of an SOA.

## 12. MoSCoW Retrospective

| Priority | Item | Status |
|---|---|---|
| M | JWT auth + roles | Done |
| M | Book + rental + fine flow | Done |
| S | Notifications, profiles | Done |
| C | Overdue scheduler | Done |
| W | Online fine payment, waitlists | Documented as future work |

---

*Companion docs: `RUBRIC_1_PROBLEM_ANALYSIS.md` (architecture rationale) and
`LINKEDIN_ARTICLE.md` (public-facing case study).*