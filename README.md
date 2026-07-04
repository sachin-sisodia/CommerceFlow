# CommerceFlow

A microservices-based e-commerce backend built with Spring Boot, demonstrating production-grade patterns used in enterprise distributed systems.

Built as a hands-on learning project to deepen practical experience with microservices architecture, service discovery, resilience patterns, caching, and containerized deployment.

## Architecture

```
                        ┌─────────────┐
                        │   Client    │
                        └──────┬──────┘
                               │
                        ┌──────▼──────┐
                        │ API Gateway │  :8080
                        │ (JWT Auth)  │
                        └──────┬──────┘
                               │
              ┌────────────────┼────────────────┐
              │                │                 │
       ┌──────▼─────┐   ┌──────▼──────┐   ┌──────▼──────┐
       │User Service│   │Product Svc  │   │Order Service│
       │   :8081    │   │   :8082     │◄──┤   :8083     │
       │            │   │  (+ Redis)  │Feign│(+Resilience4j)
       └──────┬─────┘   └──────┬──────┘   └──────┬──────┘
              │                │                 │
       ┌──────▼─────┐   ┌──────▼──────┐   ┌──────▼──────┐
       │ PostgreSQL │   │ PostgreSQL  │   │ PostgreSQL  │
       └────────────┘   └─────────────┘   └─────────────┘

              All services register with Eureka Server (:8761)
```

## Features

- **Service Discovery** — Eureka Server for dynamic service registration and lookup
- **Inter-service Communication** — Feign Client for Order Service to call Product Service
- **Resilience** — Resilience4j circuit breaker on the Order → Product call, with fallback handling and tested closed/open/half-open state transitions
- **Caching** — Redis caching on Product Service with TTL-based expiry to reduce database load
- **API Gateway** — Single entry point routing to all services via Spring Cloud Gateway
- **Security** — JWT-based authentication; Gateway validates tokens on every request except register/login, which are whitelisted
- **Containerization** — Full Docker Compose setup; one command spins up all 5 services, 3 isolated PostgreSQL databases, and Redis

## Tech Stack

Java 17 · Spring Boot 3.2.5 · Spring Cloud 2023.0.1 · Spring Security · PostgreSQL · Redis · Docker & Docker Compose · Eureka · Feign · Resilience4j · JWT (jjwt)

## Services

| Service | Port | Responsibility |
|---|---|---|
| Eureka Server | 8761 | Service registry |
| API Gateway | 8080 | Routing + JWT validation |
| User Service | 8081 | Registration, login, JWT issuance |
| Product Service | 8082 | Product catalog, Redis-cached |
| Order Service | 8083 | Order placement, calls Product Service via Feign |

## Running Locally

Requires Docker Desktop.

```bash
git clone https://github.com/sachin-sisodia/CommerceFlow.git
cd CommerceFlow
docker-compose up --build
```

All services will be available once started:
- Eureka Dashboard: `http://localhost:8761`
- API Gateway (main entry point): `http://localhost:8080`

### Example flow

**Register:**
```bash
POST http://localhost:8080/api/users/register
{
  "name": "Jane Doe",
  "email": "jane@example.com",
  "password": "password123"
}
```

**Login (returns JWT):**
```bash
POST http://localhost:8080/api/users/login
{
  "email": "jane@example.com",
  "password": "password123"
}
```

**Use the returned token for all other endpoints:**
```
Authorization: Bearer <token>
```

## Scope for Improvement

This project is a work in progress. Known gaps I'm actively addressing:

- Input validation (`@Valid`, `@NotBlank`, `@Positive`) across request DTOs
- Global exception handling with `@ControllerAdvice` for consistent error responses
- Stock availability check in Order Service before confirming an order
- Unit and integration test coverage
- Kubernetes deployment as a next step beyond Docker Compose

I'm sharing this openly because I believe showing what's incomplete is more useful — to myself and anyone reviewing this — than pretending it's finished.

## Author

**Sachin Sisodia**
Java Backend Engineer, 4+ years experience
[LinkedIn](https://linkedin.com/in/sachin-sisodia) · [GitHub](https://github.com/sachin-sisodia)
