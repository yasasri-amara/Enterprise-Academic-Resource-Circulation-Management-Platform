# MOOC Progress - Mapping Course Concepts to this Project

This file records which online course modules support the concepts demonstrated in
Bibliotech. Update the checkboxes and "hours" as you complete each module.

## Course(s) completed / in progress

| MOOC / Course | Platform | Status | Mapped project artefact |
|---|---|---|---|
| "Spring Boot Microservices" series (Ranga Karanam / in28minutes - Microservices with Spring Cloud) | Udemy | In progress | Eureka discovery, API Gateway routes, Feign clients in rental-service |
| "Master Microservices with Spring Boot and Spring Cloud" | Udemy | In progress | JWT auth filter chain, gateway pre-filter, Hystrix/Spring Cloud LoadBalancer behaviour |
| "Learning Path: Modern Java (Java 21)" | Any (e.g., Codecademy/Pluralsight) | Completed | Java 21 records used for all DTOs (`NotificationRequest`, etc.) |
| Design Thinking course (institute/DTI training) | offline / LMS | Completed | `docs/DTI_CONCEPTS.md` (concept->implementation mapping) |

## How each module contributed

1. **Spring Boot Foundations**: constructor-based DI used in every controller/service;
   `@Service`, `@Repository`, JPA repositories.
2. **Service Discovery (Eureka)**: `spring-cloud-starter-netflix-eureka-client` on all
   8 services; dashboard verification at `:8761`; second book instance LB demo.
3. **API Gateway (Spring Cloud Gateway)**: `lb://` routes; JWT pre-filter;
   `X-User-Name`/`X-User-Role` header rewriting.
4. **JWT Security (JJWT 0.12.x)**: HS256 signing, expiry, secret via `JWT_SECRET` env;
   401/403 JSON entry points instead of default Spring Security HTML.
5. **Feign Clients**: rental-service consuming book/fine/notification services through
   logical names + Spring Cloud LoadBalancer (no hard-coded URLs).
6. **Docker for Java**: Dockerfiles per service; docker-compose wiring mysql + 8 services
   with healthcheck-gated startup order.

## Verified hours (to be completed while finishing the course)

- [ ] Week 1: Spring Boot + JPA + MySQL (record actual hours) -> done for all 6 services
- [ ] Week 2: Eureka + discovery demo (hours: ___)
- [ ] Week 3: Gateway routes + JWT pre-filter (hours: ___)
- [ ] Week 4: Feign + LoadBalancer + duplicate-borrow (hours: ___)
- [ ] Week 5: Docker Compose healthchecks (hours: ___)
- [ ] Week 6: DTI course completion + article review (hours: ___)

Fill in actual course names/links and hours here before submission.