# Java Microservices REST API

A production-grade REST API built with Spring Boot, featuring JWT authentication, role-based access control (RBAC), PostgreSQL persistence, pagination, and Docker deployment — demonstrating enterprise Java backend engineering patterns.

## Tech Stack
`Java 17` `Spring Boot 3` `Spring Security` `PostgreSQL` `JWT (JJWT)` `JPA/Hibernate` `Maven` `Docker` `JUnit 5`

## Features
- **JWT Authentication** — stateless token-based auth with configurable expiration
- **Role-Based Access Control** — USER / MANAGER / ADMIN roles with method-level `@PreAuthorize` enforcement
- **User Management** — registration, login, BCrypt password hashing, duplicate detection
- **Product API** — full CRUD with pagination, sorting, keyword search, category filtering, price range queries
- **Soft deletes** — products are deactivated not destroyed, preserving data integrity
- **Global exception handling** — structured JSON error responses for all failure modes
- **Input validation** — Jakarta Bean Validation on all request bodies
- **15 integration tests** — MockMvc tests covering auth flows, RBAC enforcement, and product operations
- **Docker multi-stage build** — lean production image with Alpine JRE

## Architecture
```
AuthController    →  AuthService     →  UserRepository (JPA)
                                     →  JwtUtil (token generation)

ProductController →  ProductService  →  ProductRepository (JPA + custom JPQL)

JwtAuthFilter     →  validates Bearer token on every request
SecurityConfig    →  defines endpoint access rules + RBAC
GlobalExceptionHandler → structured JSON errors
```

## API Endpoints

### Auth (Public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/auth/register | Register new user, returns JWT |
| POST | /api/auth/login | Login, returns JWT |

### Products
| Method | Endpoint | Role Required | Description |
|--------|----------|---------------|-------------|
| GET | /api/products | Public | List all (paginated) |
| GET | /api/products/{id} | Public | Get by ID |
| GET | /api/products/search?keyword= | Public | Full-text search |
| GET | /api/products/category/{cat} | Public | Filter by category |
| GET | /api/products/price-range | Public | Filter by price |
| POST | /api/products/create | ADMIN / MANAGER | Create product |
| PUT | /api/products/{id} | ADMIN / MANAGER | Update product |
| DELETE | /api/products/delete/{id} | ADMIN only | Soft delete |
| GET | /api/products/admin/stats | ADMIN only | Inventory stats |
| GET | /api/products/admin/low-stock | ADMIN / MANAGER | Low stock alerts |

## Quick Start
```bash
git clone https://github.com/yashtony/java-microservices-api
cd java-microservices-api

# Run with H2 in-memory DB (no setup needed)
mvn spring-boot:run

# Run tests
mvn test

# Docker
docker build -t java-api .
docker run -p 8080:8080 java-api

# With PostgreSQL
docker run -p 8080:8080 \
  -e DATABASE_URL=jdbc:postgresql://localhost:5432/apidb \
  -e DB_DRIVER=org.postgresql.Driver \
  -e DB_USER=postgres \
  -e DB_PASSWORD=secret \
  java-api
```

## Test Results
```
15 integration tests — 15 passed
Covers: registration, login, duplicate detection,
        RBAC enforcement, product CRUD, JWT validation
```

## Security Design
- Passwords hashed with BCrypt (strength 10)
- JWT signed with HMAC-SHA256
- Stateless sessions — no server-side session storage
- Method-level RBAC via `@PreAuthorize`
- Global exception handler prevents stack trace leakage

## Author
Yash Shah — M.S. Computer Science, UT Arlington (May 2026)
