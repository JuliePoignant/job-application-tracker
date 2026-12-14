# Job Application Tracker

A Spring Boot REST API for tracking job applications: companies, application statuses, and follow-up reminders.

I am a front-end developer (React, Next.js, TypeScript) building back-end skills with Java and Spring Boot. This repository is my hands-on training ground, committed day by day.

## Current state

The project started as a plain Java console prototype and is now a Spring Boot 4.2 REST API, compiled for Java 21 and built with Maven. Data is currently stored in memory; persistence with JPA and a SQL database is the next major step.

The API follows a layered architecture:

- **Controller** (`ApplicationController`, `HealthController`): HTTP endpoints, request/response handling, and status codes
- **Service** (`ApplicationService`): application logic, DTO conversion, and not-found handling
- **Repository** (`InMemoryApplicationRepository`): in-memory storage with generated identifiers
- **DTOs**: separate input and output contracts (`CreateApplicationRequest`, `UpdateApplicationStatusRequest`, `ApplicationResponse`), so clients can only send and receive the fields the API exposes
- **Domain model**: `Company` as an immutable `record`, `Application` as a class with follow-up business rules (reminder after 7 days without a reply, urgent reminder after 14 days), and `Status` as an `enum` (`SENT`, `INTERVIEW`, `REJECTED`, `OFFER`)

Input validation uses Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@NotNull`, `@Min`), and a custom `ApplicationNotFoundException` is translated into HTTP 404 responses.

## API endpoints

| Method | Path | Description | Success status |
| --- | --- | --- | --- |
| `GET` | `/api/health` | Application health check | 200 |
| `GET` | `/api/applications` | List all applications | 200 |
| `GET` | `/api/applications/{id}` | Get one application | 200 |
| `POST` | `/api/applications` | Create an application | 201 |
| `PATCH` | `/api/applications/{id}/status` | Update an application's status | 200 |
| `DELETE` | `/api/applications/{id}` | Delete an application | 204 |

Unknown identifiers return 404, invalid request bodies return 400, and unsupported methods on an existing path return 405.

Example creation request:

```json
{
  "companyName": "Sopra Steria",
  "city": "Nantes",
  "remote": false,
  "position": "Junior Java React developer",
  "status": "SENT",
  "daysSinceApplication": 0
}
```

## Build, test, and run

Run the unit tests:

```bash
mvn test
```

Start the API:

```bash
mvn spring-boot:run
```

The API then listens on `http://localhost:8080`. Requires JDK 21 or later and Maven.

## Learning notes

Day-by-day learning notes are kept in [`NOTES.md`](NOTES.md), including pitfalls such as `==` vs `.equals()` for strings, records vs classes, interface vs abstract class, checked vs unchecked exceptions, dependency injection, DTO validation, and HTTP status code choices.

## Roadmap

- [x] Java core: types, strings, conditions, loops, arrays
- [x] Object-oriented design: classes, encapsulation, records, composition
- [x] Enums, interfaces, inheritance, polymorphism
- [x] Collections, generics, streams, Optional
- [x] Exceptions and unit tests with JUnit 5
- [x] Spring Boot REST API with layered architecture, DTOs, and validation
- [ ] Persistence with JPA and a SQL database
- [ ] Security, Docker, and CI with GitHub Actions
- [ ] React front-end

## About me

Front-end developer based in Vendée, France, working with React, Next.js and TypeScript, currently expanding towards full-stack development with Java and Spring Boot.

- Portfolio: https://www.julie-poignant.fr/
- GitHub: https://github.com/JuliePoignant