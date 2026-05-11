# Loan Application Processing

Small Java backend project for a junior Java developer resume. The system accepts loan applications, stores them in PostgreSQL and sends them to an automatic scoring service through Kafka.

## Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- PostgreSQL
- Flyway
- Apache Kafka
- Spring Security
- JWT
- Spring Boot Actuator
- Docker Compose
- JUnit 5
- Mockito
- Swagger UI
- GitHub Actions

## Services

`application-service` provides REST API, checks JWT tokens, stores applications and publishes Kafka events.

`scoring-service` reads created applications from Kafka, applies simple scoring rules and publishes the result.

`common-events` contains shared Kafka event classes used by both services.

## Run

```bash
docker compose up -d --build
```

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

Health check:

```text
http://localhost:8080/actuator/health
```

Default credentials:

```text
username: demo
password: demo123
```

## API examples

Login:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "demo",
    "password": "demo123"
  }'
```

Create application:

```bash
curl -X POST http://localhost:8080/api/applications \
  -H "Authorization: Bearer <accessToken>" \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Ivan Petrov",
    "age": 30,
    "monthlyIncome": 90000,
    "requestedAmount": 500000,
    "termMonths": 24
  }'
```

Get applications:

```bash
curl http://localhost:8080/api/applications \
  -H "Authorization: Bearer <accessToken>"
```

Get application by id:

```bash
curl http://localhost:8080/api/applications/{id} \
  -H "Authorization: Bearer <accessToken>"
```

Cancel application:

```bash
curl -X PATCH http://localhost:8080/api/applications/{id}/cancel \
  -H "Authorization: Bearer <accessToken>"
```

## Scoring rules

- age is less than 18: `REJECTED`
- monthly income is less than 30000: `REJECTED`
- requested amount is greater than monthly income multiplied by 24: `MANUAL_REVIEW`
- otherwise: `APPROVED`

## Tests

If Maven and Java 17 are installed:

```bash
mvn test
```

If Maven is not installed locally:

```bash
docker run --rm -v "%cd%":/workspace -w /workspace maven:3.9.9-eclipse-temurin-17 mvn test
```

The test suite includes unit tests for business logic and an integration test for the secured application API. The integration test starts the Spring context, applies Flyway migrations to an in-memory database, logs in through `/api/auth/login` and checks that creating an application requires a valid JWT token.

## Configuration

Main environment variables for `application-service`:

| Variable | Description | Default |
| --- | --- | --- |
| `SPRING_DATASOURCE_URL` | PostgreSQL connection URL | `jdbc:postgresql://localhost:5432/loan_applications` |
| `SPRING_DATASOURCE_USERNAME` | PostgreSQL username | `loan_user` |
| `SPRING_DATASOURCE_PASSWORD` | PostgreSQL password | `loan_password` |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | Kafka bootstrap servers | `localhost:9092` |
| `APP_USER_USERNAME` | API username | `demo` |
| `APP_USER_PASSWORD` | API password | `demo123` |
| `JWT_SECRET` | Secret key for HS256 JWT tokens | `demo-secret-key-for-local-development-123456` |

## Resume description

Developed a Java 17 Spring Boot project for loan application processing. Implemented REST API, JWT authorization with Spring Security, PostgreSQL persistence with Spring Data JPA, Flyway migrations, asynchronous integration through Apache Kafka, a separate scoring service, Docker Compose environment, Actuator health checks, unit and integration tests with JUnit and Mockito, Swagger UI and GitHub Actions CI.
