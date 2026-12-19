# Job Application Tracker

A Spring Boot REST API for tracking job applications: companies, application statuses, and follow-up reminders.

I am a front-end developer (React, Next.js, TypeScript) building back-end skills with Java and Spring Boot. This repository is my hands-on training ground, committed day by day.

## Current state

The project started as a plain Java console prototype and is now a Spring Boot 4.2 REST API, compiled for Java 21 and built with Maven. Data is persisted in PostgreSQL 17 (Docker Compose) through Spring Data JPA and Hibernate, and the schema is versioned with Flyway migrations. The API is secured with Spring Security and stateless JWT authentication.

The API follows a layered architecture:

- **Controller** (`ApplicationController`, `AuthController`, `HealthController`): HTTP endpoints, request/response handling, and status codes
- **Service** (`ApplicationService`, `AuthService`, `AppUserDetailsService`): application logic, DTO conversion, company de-duplication, not-found handling, and login/token issuing
- **Repositories** (`ApplicationRepository`, `CompanyRepository`, `AppUserRepository`): Spring Data JPA interfaces, including derived queries such as `findByStatus` and `findByNameAndCity`
- **DTOs**: separate input and output contracts (`CreateApplicationRequest`, `UpdateApplicationStatusRequest`, `ApplicationResponse`, `LoginRequest`, `LoginResponse`), so clients can only send and receive the fields the API exposes
- **Domain model**: `Company` and `Application` as JPA entities linked by a `@ManyToOne` relation, `AppUser` for the single account, follow-up business rules on `Application` (reminder after 7 days without a reply, urgent reminder after 14 days), `Status` as an `enum` (`SENT`, `INTERVIEW`, `REJECTED`, `OFFER`) stored as text, and `RemoteMode` (`NONE`, `PARTIAL`, `FULL`) on each application, since remote work describes the offer rather than the company
- **Security** (`SecurityConfig`): stateless Spring Security filter chain, BCrypt password hashing, HS256-signed JWTs, authenticated-only access to the application endpoints, and CORS restricted to the local React front-end origin (`http://localhost:5173`)

Input validation uses Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@NotNull`, `@Min`). Errors are returned in a consistent JSON format (`timestamp`, `status`, `error`, `message`, `path`) by a global exception handler (`@RestControllerAdvice`): unknown identifiers return 404, invalid request bodies return 400 with a message naming every invalid field, unreadable JSON returns 400 with a generic message, and invalid credentials return a deliberately generic 401.

The application list can be filtered by status and is paginated and sorted in the database, for example `GET /api/applications?status=SENT&page=0&size=10&sort=daysSinceApplication,desc`. Responses carry the page content plus metadata (`totalElements`, `totalPages`, `number`, `size`).

Authentication is stateless: `POST /api/auth/login` checks the credentials against the database (BCrypt hashes, never plain text) and returns a signed JWT. Clients send it back as `Authorization: Bearer <token>`. This is a personal, single-user application: every application endpoint requires authentication, and there is no public or demo account. Requests without a valid token return 401. The JWT signing secret can be overridden with the `JWT_SECRET` environment variable.

The database schema lives in Flyway migrations under `src/main/resources/db/migration` and Hibernate runs in `validate` mode, so it checks the schema instead of modifying it.

The API is documented with OpenAPI (springdoc): once the application is running, Swagger UI is available at `http://localhost:8080/swagger-ui.html` and the OpenAPI description at `http://localhost:8080/v3/api-docs`. The documentation declares the Bearer JWT scheme, so protected endpoints can be tried from Swagger UI after using its Authorize button.

## API endpoints

| Method | Path | Description | Success status |
| --- | --- | --- | --- |
| `GET` | `/api/health` | Application health check (public) | 200 |
| `POST` | `/api/auth/login` | Log in and receive a JWT (public) | 200 |
| `GET` | `/api/applications` | List applications, optional `status` filter, paginated (`page`, `size`, `sort`) — authenticated | 200 |
| `GET` | `/api/applications/{id}` | Get one application | 200 |
| `POST` | `/api/applications` | Create an application — authenticated | 201 |
| `PATCH` | `/api/applications/{id}/status` | Update an application's status — authenticated | 200 |
| `DELETE` | `/api/applications/{id}` | Delete an application — authenticated | 204 |

Unknown identifiers return 404, invalid or unreadable request bodies return 400, unsupported methods on an existing path return 405, and missing or invalid tokens return 401.

Example login request:

```json
{
  "username": "<your username>",
  "password": "<your password>"
}
```

Example creation request (with a valid token in the `Authorization` header):

```json
{
  "companyName": "Sopra Steria",
  "city": "Nantes",
  "remoteMode": "PARTIAL",
  "position": "Junior Java React developer",
  "status": "SENT",
  "daysSinceApplication": 0
}
```

Example error response:

```json
{
  "timestamp": "2026-12-15T11:42:01Z",
  "status": 400,
  "error": "Bad Request",
  "message": "companyName: must not be blank, daysSinceApplication: must be greater than or equal to 0",
  "path": "/api/applications"
}
```

## Build, test, and run

Start the database:

```bash
docker compose up -d
```

Run the tests (JUnit 5 unit tests for the domain rules, Mockito unit tests for the service layer, MockMvc tests for the HTTP layer including security rules: 401 without a token, authenticated writes, public login):

```bash
mvn test
```

Start the API:

```bash
mvn spring-boot:run
```

Flyway applies the migrations on startup. The API then listens on `http://localhost:8080`. Requires JDK 21 or later, Maven, and Docker.

## Learning notes

Day-by-day learning notes are kept in [`NOTES.md`](NOTES.md), including pitfalls such as `==` vs `.equals()` for strings, records vs classes, interface vs abstract class, checked vs unchecked exceptions, dependency injection, DTO validation, global error handling, JPA entities, derived queries, pagination, Flyway migrations, Spring Security with JWT, CORS, Mockito service tests, safe schema refactors with data backfill, and simplifying access rules to match real use.

## Roadmap

- [x] Java core: types, strings, conditions, loops, arrays
- [x] Object-oriented design: classes, encapsulation, records, composition
- [x] Enums, interfaces, inheritance, polymorphism
- [x] Collections, generics, streams, Optional
- [x] Exceptions and unit tests with JUnit 5
- [x] Spring Boot REST API with layered architecture, DTOs, and validation
- [x] Global JSON error handling, OpenAPI documentation, and MockMvc controller tests
- [x] Persistence with JPA, PostgreSQL, pagination, and Flyway migrations
- [x] Security with Spring Security, JWT, CORS, and security tests
- [x] API consolidation: three-state remote mode moved onto applications (Flyway V4), single-account access with the demo user removed (Flyway V5), readable 400 errors, Swagger Bearer authorization
- [ ] Docker packaging and CI with GitHub Actions
- [ ] React front-end

## About me

Front-end developer based in Vendée, France, working with React, Next.js and TypeScript, currently expanding towards full-stack development with Java and Spring Boot.

- Portfolio: https://www.julie-poignant.fr/
- GitHub: https://github.com/JuliePoignant


