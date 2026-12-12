# Job Application Tracker

A Java learning project that will grow into a Spring Boot REST API for tracking job applications: companies, application statuses, and follow-up reminders.

I am a front-end developer (React, Next.js, TypeScript) building back-end skills with Java and Spring Boot. This repository is my hands-on training ground, committed day by day.

## Current state

Console prototype in plain Java 21, built with Maven. No framework yet: the goal of this first phase is to master the language and object-oriented design before adding Spring Boot.

What is already in place:

- `Company` as an immutable `record`, with a custom `toString()`
- `Application` as a class composed with a `Company`, with business rules for follow-ups: a reminder after 7 days without a reply, an urgent reminder after 14 days
- `Status` as an `enum` (`SENT`, `INTERVIEW`, `REJECTED`, `OFFER`) with a French display label for each value, replacing error-prone status strings
- A `Summarizable` interface implemented by both `Company` and `Application`, used through a polymorphic array
- An abstract `Reminder` class with `EmailReminder` and `ConsoleReminder` subclasses, each formatting its follow-up message differently
- `ApplicationTracker` managing a collection of applications and computing response statistics
- Day-by-day learning notes in [`NOTES.md`](NOTES.md), including pitfalls such as `==` vs `.equals()` for strings, encapsulation, records vs classes, `static` vs instance members, and interface vs abstract class

## Build

```bash
mvn compile
```

Requires JDK 21 or later and Maven.

## Roadmap

- [x] Java core: types, strings, conditions, loops, arrays
- [x] Object-oriented design: classes, encapsulation, records, composition
- [x] Enums, interfaces, inheritance, polymorphism
- [ ] Collections, generics, streams, `Optional`
- [ ] Exceptions and unit tests with JUnit 5
- [ ] Spring Boot REST API
- [ ] Persistence with JPA and a SQL database
- [ ] Security, Docker, and CI with GitHub Actions
- [ ] React front-end

## About me

Front-end developer based in Vendée, France, working with React, Next.js and TypeScript, currently expanding towards full-stack development with Java and Spring Boot.

- Portfolio: https://www.julie-poignant.fr/
- GitHub: https://github.com/JuliePoignant
