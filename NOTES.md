# Java learning notes

## Day 1 — December 11, 2026: Java basics

If I try to reassign new value to a final variable like TARGET_JOB I get an error :

```Cannot assign a value to final variable 'TARGET_JOB'```

How to get length :
- for a string : `text.length();`
- for an array : `array.length;`

`==` checks if two references point to the same object in memory. String literals are shared through the **string pool**, which can make `==` look like it works.
`.equals()` checks if two strings have the same content, character by character. Always use `.equals()` for strings.


When dividing, prefer using `double` instead of `int` if you need a decimal result. `int / int` gives an int and silently drops the decimal part.

Avoid the use of parallel arrays to store different information of the same items (example in ConsoleTracker).

Like in JavaScript, the order of conditions matter. Always check invalid cases first, then valid ranges from smallest to largest.

Every branch of code should be exercised by at least one test case, including boundary values.

## Day 2 — December 12, 2026: Object-oriented design

A class is a blueprint: it defines fields (data) and methods (behavior). Each object created with `new` is an instance of the class.

**Encapsulation**: fields are `private`, so they cannot be accessed from outside. For example, `company.name` gives the error `'name' has private access in 'fr.julie.Company'`. Data is read through getters (`getName()`, or `isRemote()` for a boolean) and changed through setters, only when it should be allowed to change.

The **constructor** has the same name as the class and no return type. It initializes the object when it is created. Inside it, `this.name` means the field of the object being created, to distinguish it from the parameter with the same name.

`System.out.println(object)` automatically calls the object's `toString()` method. If the method has another name, like `toFullText()`, Java ignores it and uses the default `toString()` from `Object`, which prints something like `fr.julie.Company@3f7a9c1e`. Adding `@Override` above `toString()` makes the compiler check that the method really overrides an existing one.

Fields that never change after creation should be `final`. An object whose data never changes is **immutable**.

A **record** is a short way to write an immutable data class. Java generates the constructor, the accessors (`name()` instead of `getName()`), `equals()`, `hashCode()` and `toString()`. Two records with the same values are equal with `.equals()`, even if they are two different objects (`==` is still `false`).

Use a record for fixed data, like `Company`. Use a regular class for objects with a life cycle, like `Application`, whose status changes over time.

**Composition**: an object can contain another object. An `Application` contains a `Company`, and the same `Company` object can be shared by several applications.

`static` means "belongs to the class", shared by all instances. Non-static means "belongs to each object". A static method like `main` cannot access non-static fields, because no object exists yet: `non-static variable applications cannot be referenced from a static context`. Class constants (`private static final int ...`) are declared at the top of the class, before the instance fields.

## Day 3 - December 12, 2026: Enums, interfaces, inheritance

- An enum replaces error-prone status strings with a fixed set of values.
  Each constant can carry data, here a French display label.
- Compare enum values with == and !=, not .equals(): it is idiomatic
  and null-safe.
- `Status.valueOf("INTERVIEW")` converts an exact constant name back to
  the enum value; a typo throws IllegalArgumentException, and an
  uncaught exception stops the program.
- A getter must return the real field value, not a display version.
  Returning the French label from `getStatus()` silently broke the
  response counter (7 out of 7 instead of 3 out of 7).
- The declared type of a variable decides which methods are accessible;
  the real type of the object decides which implementation runs.
  A Summarizable[] only exposes `summary()`, even when it holds
  Application objects.
- An array is not one of its elements: a polymorphic array must contain
  the objects themselves, not another array.
- A method that returns a value is more flexible than one that prints:
  the caller decides what to do with the result.
- An abstract class cannot be instantiated. It shares state, a
  constructor, and concrete methods with its subclasses, which complete
  the abstract methods. A class extends only one class.
- An interface is a contract: no instance state, no constructor, only
  constants and method signatures (plus default and static methods
  since Java 8). A class can implement several interfaces.
- Abstract class for "is a" families sharing code, interface for
  "can do" capabilities shared by unrelated classes.

## Day 4 - December 13, 2026: List, stream, lambdas, Exceptions

- A `List<Application>` grows and shrinks with add, remove, get and size,
  unlike a fixed-size array. `List.of(...)` and `stream.toList()` create
  immutable lists; `new ArrayList<>()` creates a modifiable one. Choose
  the collection according to the usage.
- A stream is a pipeline: a source, intermediate operations (filter,
  map, sorted), and a terminal operation (toList, count, collect).
  It never modifies the original list.
- A lambda such as `application -> application.getStatus() == Status.SENT`
  can often be replaced by a method reference, `Application::isUrgent`.
- Boundary values matter: filtering follow-ups with > 7 instead of >= 7
  was a silent bug, invisible because no test data had exactly 7 days.
- groupingBy with `counting()` builds a `Map<Status, Long>`; a Set removes
  duplicates using equals and hashCode, generated by records.
- Optional expresses "maybe a result, maybe not". Use map and orElse
  instead of calling `get()` directly.
- A catch block only catches the declared type or its subtypes. Throwing
  **ApplicationNotFoundException** where **IllegalArgumentException** was caught
  let the exception crash the program.
- Read a stack trace top to bottom: type and message first, then the
  path from where the exception was born to its caller.
- Each exception has a role: invalid argument versus not found, which
  will become HTTP 400 versus 404 in the API.
- Business exceptions are usually unchecked (RuntimeException) so they
  can bubble up to a global error handler without forcing every layer
  to declare throws. Checked exceptions fit recoverable situations.
- Unit tests need minimal, explicit data. Testing every boundary value
  (6, 7, 14, 15 days) locks the business rules against regressions.

## Day 5 - December 14, 2026 : Spring Boot REST API with layered architecture, DTOs, and validation

Spring Boot day: from console prototype to a working REST API.

- Merged a Spring Initializr project (Spring Boot 4.2.0, `spring-boot-starter-webmvc`, `spring-boot-starter-validation`) into the existing Maven repository, keeping the domain classes and JUnit tests.
- First startup failure: `MissingWebServerFactoryBeanException` even though Tomcat was on the classpath. Root cause: `SpringApplication.run(Application.class, args)` pointed at my domain class `Application` instead of the `@SpringBootApplication` class, so auto-configuration never ran. Lesson: the class passed to `run` is the configuration source, not just a name.
- `GET /api/health` returns `{"status":"UP","application":"job-application-tracker"}`, with the application name injected from `application.properties` via `@Value`.
- Layered architecture, one class at a time: `@Repository` (in-memory `LinkedHashMap` + `AtomicLong` ids, returns a copy to protect internal state), `@Service` (business logic, maps domain objects to DTOs), `@RestController` (HTTP only, delegates to the service). Dependencies are injected through constructors, which keeps classes testable and fields `final`.
- DTOs as records: `ApplicationResponse` is the public JSON contract (it adds the id and the computed `followUpMessage`), `CreateApplicationRequest` defines what clients may send (no id, no computed fields). The domain model is never exposed directly.
- Full CRUD with correct HTTP semantics: `POST` → 201, `GET` list and by id → 200, `PATCH /{id}/status` → 200, `DELETE` → 204, unknown id → 404 through an exception annotated with `@ResponseStatus(NOT_FOUND)`.
- Input validation with Bean Validation: `@NotBlank`, `@NotNull` and `@Min(0)` on the request DTOs, triggered by `@Valid` in the controller. Invalid requests are rejected with 400 before the service is called. The annotations alone do nothing without `@Valid`.
- PowerShell testing pitfalls: accented characters in a JSON body need UTF-8 bytes, otherwise the server answers 400; console display encoding (mojibake) is a separate issue from what the server actually stored.

## Day 6 - December 15, 2026 : error handling, debugging, OpenAPI documentation, tests

Making the API cleaner, documented, and automatically tested.

- Global error handling: an `ErrorResponse` record (`timestamp`, `status`, `error`, `message`, `path`) and a `@RestControllerAdvice` class, `GlobalExceptionHandler`, replace Spring Boot's default Whitelabel error pages. `ApplicationNotFoundException` now becomes a JSON 404, and Bean Validation failures (`MethodArgumentNotValidException`) become a JSON 400 whose message names every invalid field, built with a stream over `getFieldErrors()` and `Collectors.joining(", ")`. `getDefaultMessage()` explains why a field was rejected; `getRejectedValue()` only repeats the bad value.
- Debugging lesson: a 400 without my `message` field meant my handler never ran. The server log showed `HttpMessageNotReadableException` — PowerShell had stripped the double quotes from the JSON passed to `curl.exe`, so the body was not valid JSON and died before validation. Escaping the quotes (`\"`) fixed the test command. Read the log before blaming the code.
- Service refactoring: the repeated find-or-throw logic in `getApplicationById` and `updateApplicationStatus` now lives in one private `findApplicationOrThrow(id)` method. The `@ResponseStatus` annotation was removed from `ApplicationNotFoundException`: the exception is pure domain again, and all HTTP translation lives in the global handler.
- OpenAPI documentation with springdoc: version 3.2.0 is the line for Spring Boot 4 (2.x targets Spring Boot 3). Swagger UI at `/swagger-ui.html` lists and can execute every endpoint. An `OpenApiConfig` `@Configuration` class provides an `OpenAPI` bean with title, description, and version; `@Tag` and `@Operation` annotations give each endpoint a clear English summary.
- MockMvc controller tests with `@WebMvcTest`, which loads only the web layer (controller, JSON conversion, validation, exception handler) and replaces the service with a Mockito mock via `@MockitoBean`. Spring Boot 4 moved these annotations: `@WebMvcTest` now lives in `org.springframework.boot.webmvc.test.autoconfigure`, and `@MockitoBean` replaces the removed `@MockBean` — most online tutorials still show the Spring Boot 3 imports. Three tests cover the list endpoint (200 + JSON fields), the unknown-id case (mock throws, handler answers JSON 404), and invalid input (400 naming the faulty fields, service never called). Java text blocks (`"""..."""`) make JSON request bodies readable without escaping quotes, and `containsString` keeps assertions independent of the validation message language.


## Day 7 - December 17, 2026: JPA, PostgreSQL, pagination and Flyway

Replacing in-memory storage with a real database.

- PostgreSQL 17 runs in Docker Compose (`compose.yaml`, service `db`, named volume so data survives container restarts). The `docker` command is only a client: Docker Desktop must be running for the engine to answer, otherwise the error mentions the missing `dockerDesktopLinuxEngine` pipe.
- Spring Boot connects through `spring-boot-starter-data-jpa` (JPA, Hibernate, Spring Data) and the PostgreSQL JDBC driver in `runtime` scope. Hikari is the connection pool; `spring.jpa.show-sql=true` logs every generated query, which is how you learn what the ORM does behind your back.
- A `record` cannot be a JPA entity: Hibernate needs to create an empty object and fill its fields, so entities are regular classes with a `protected` no-argument constructor. `Company` went back from record to class, keeping its record-style accessors `name()`, `city()`, `remote()` so existing code did not break, plus hand-written `equals`/`hashCode` on the business fields, without the id.
- Entity ids are `Long`, not `long`: before insertion the id is `null`, which is how Spring Data knows the object is new and must be inserted rather than updated. A primitive `long` defaults to `0` and looks like an existing row.
- `@ManyToOne` on `Application.company` becomes a `company_id` foreign key column. `@Enumerated(EnumType.STRING)` stores the enum name as text; the default ordinal storage would silently change meaning if the enum constants were reordered. Hibernate even generated a `check` constraint listing the allowed statuses.
- Spring Data repositories are interfaces extending `JpaRepository<Entity, Long>`; Spring generates the implementation, including `save`, `findById`, `findAll` and `delete`. Derived query methods are parsed from their names: `findByNameAndCityAndRemote(...)` and `findByStatus(...)` become `WHERE` clauses with no SQL written by hand, and a wrong field name fails at startup.
- The service layer barely changed when storage moved from a hand-written in-memory map to PostgreSQL: same controller, same DTOs. That is the payoff of the layered architecture. `save` returns the entity with its database-generated id, and that returned value is what gets mapped to the response DTO. Companies are looked up before creation so the same company is reused instead of duplicated.
- Filtering, pagination and sorting happen in the database, not in Java. `Page<ApplicationResponse>` carries the content plus metadata (`totalElements`, `totalPages`, `number`, `size`) that a front-end needs for page controls. Pages are zero-based. `@PageableDefault` sets the default page size and sort (oldest applications first, which is the useful order for follow-ups), and springdoc needs `@ParameterObject` on the `Pageable` parameter to document `page`, `size` and `sort` as separate query parameters instead of one JSON blob.
- Mockito rule learned the hard way: once one argument uses a matcher such as `any(Pageable.class)`, every argument must be a matcher, so a raw `null` becomes `isNull()`.
- Flyway versions the schema as SQL files in `src/main/resources/db/migration`, named `V1__description.sql` with two underscores. On Spring Boot 4, `spring-boot-starter-flyway` is required; `flyway-core` alone starts without running migrations, and PostgreSQL support lives in the separate `flyway-database-postgresql` module.
- `ddl-auto=validate` stops Hibernate from touching the schema; it only checks that entities match the tables and refuses to start otherwise. `baseline-on-migrate=true` adopts an existing database at version 1 without re-running `V1`, while an empty database runs every migration for real, which was verified on a second database.
- A migration that has been applied must never be edited: Flyway stores a checksum and refuses to start if the file changed. Every schema change is a new numbered file, for example `V2` adding a unique constraint on `companies(name, city, remote)` so duplicate companies are impossible even under concurrent requests.
- SQL dialects differ: the first draft of `V1` was MySQL (`AUTO_INCREMENT`, backticks, `IF NOT EXISTS`). PostgreSQL uses `generated by default as identity`, plain identifiers, and migrations should fail loudly instead of hiding behind `IF NOT EXISTS`.

## Day 8 - December 18, 2026: Spring Security, JWT, roles, CORS and tests

Locking the API down and proving the locks work.

- Adding Spring Security closes everything by default: every endpoint requires authentication until you explicitly open it. On Spring Boot 4 the generated-password log line from older versions no longer appears; the browser login page is the visible sign that the default security is active.
- `SecurityConfig` declares a stateless filter chain: CSRF disabled (no browser session cookie to forge), `SessionCreationPolicy.STATELESS`, form login and HTTP Basic disabled, and an `HttpStatusEntryPoint` so unauthenticated API calls get a plain **401** instead of a redirect to an HTML login page. Only `/api/health`, `/api/auth/**` and the Swagger/OpenAPI paths are `permitAll`; everything else is `authenticated`.
- Users live in the database: Flyway migration `V3` creates the `users` table, `AppUser` is the JPA entity (named `AppUser` to avoid clashing with Spring Security's own `User` class) and `Role` is an enum (`ADMIN`, `USER`) stored as text. The Java field `passwordHash` maps explicitly to the `password_hash` column with `@Column(name = ...)`, same habit as `days_since_application`.
- Passwords are never stored in plain text: the `PasswordEncoder` bean is BCrypt, and only the hash reaches the database. Demo accounts are seeded once at startup by checking `findByUsername(...)` first. The trap: building the object inside `orElseGet` is not enough, the `save(...)` call inside the lambda is what actually writes the row. Unused-variable warnings from IntelliJ were the clue.
- `AppUserDetailsService` is a **class** implementing Spring Security's `UserDetailsService` interface: it loads the `AppUser` by username and translates it into a Spring `UserDetails`. `.roles(role.name())` adds the `ROLE_` prefix, turning `ADMIN` into the authority `ROLE_ADMIN`. Unknown usernames throw `UsernameNotFoundException`, which Spring turns into a generic authentication failure so attackers cannot enumerate accounts. The `AuthenticationManager` bean is exposed from `AuthenticationConfiguration` so the login service can call it.
- JWT signing uses a symmetric HmacSHA256 key read from configuration (`app.jwt.secret`, overridable through the `JWT_SECRET` environment variable, with a development-only default). `JwtEncoder` signs tokens at login, `JwtDecoder` verifies signature and expiration on every request, and `.oauth2ResourceServer(oauth2 -> oauth2.jwt(...))` plugs that verification into the filter chain: no hand-written filter needed. A malformed token is rejected with 401 and an `invalid_token` challenge before any controller runs. Note that a fake-token test does not prove the encoder/decoder beans exist, since garbage is rejected at decoding time, before signature checking.
- Login is `POST /api/auth/login`: `LoginRequest`/`LoginResponse` records, an `AuthService` that authenticates through the `AuthenticationManager` and builds a signed token whose claims carry issuer, issued-at, expiration, subject and a `roles` list. Claims are signed, not encrypted: anyone holding the token can read them, so no sensitive data ever goes in. Two traps met here: `@Value` belongs on the constructor **parameter** (on the field alone, Spring looks for a `Long` bean and fails to start), and IntelliJ happily imports Swagger's `@RequestBody` instead of Spring's, which silently stops the JSON body from being bound. A missing `@Service` annotation also means Spring never instantiates the class, however correct its code is.
- A wrong password raises `BadCredentialsException`; a handler in `GlobalExceptionHandler` turns it into a 401 with the usual JSON error format and a deliberately generic message ("Identifiants invalides") that does not reveal whether the username or the password was wrong.
- Roles: by default Spring Security only reads the standard `scope`/`scp` claims, so a `JwtAuthenticationConverter` bean teaches it to read the custom `roles` claim and map each entry to a `SimpleGrantedAuthority`. Access rules then split by HTTP method: `GET /api/applications/**` for any authenticated user, `POST`/`PATCH`/`DELETE` for `hasRole("ADMIN")` only. `hasRole("ADMIN")` adds the `ROLE_` prefix itself; writing `hasRole("ROLE_ADMIN")` would look for `ROLE_ROLE_ADMIN` and refuse everyone. **401** means "I don't know who you are", **403** means "I know who you are, and you may not do this".
- CORS prepares the React front-end: the API allows exactly `http://localhost:5173` (never `*` on an authenticated API), the methods `GET`, `POST`, `PATCH`, `DELETE`, `OPTIONS`, and the `Authorization` and `Content-Type` headers. Only browsers enforce CORS; the preflight `OPTIONS` request can be simulated with curl, and a non-allowed origin is refused with 403.
- Mockito unit test for the service layer: `@Mock` repositories, `@InjectMocks` builds the real `ApplicationService` with the fakes, no Spring context and no database. `thenAnswer(invocation -> invocation.getArgument(0))` makes the mocked `save` return its argument like the real one, and `verify(companyRepository, never()).save(any())` proves an existing company is reused rather than recreated. `assertThrows` covers the unknown-id path. Import trap of the day: `any` exists in both Hamcrest and Mockito; the Mockito one is the right import here.
- Security tests: the Day 6 MockMvc tests broke with 401/403 once the API was locked, which is a test doing its job when behaviour changes. `@Import(SecurityConfig.class)` loads the real security rules into the `@WebMvcTest` slice, and the `jwt()` post-processor simulates a valid token with chosen authorities (`.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))`) without a real login. New tests prove the refusals: no token returns 401, a `ROLE_USER` token on a write returns 403 before validation even runs, and the public login endpoint returns the token issued by the (mocked) `AuthService`.

## Day 9 - December 19, 2026: API consolidation, remote mode, simplified access

Consolidating the API around real use instead of a generic model, before the holidays.

- Remote work is no longer a boolean. A new `RemoteMode` enum (`NONE`, `PARTIAL`, `FULL`, each with a French label) replaces `remote: true/false`, because real offers come in three flavours: on-site, hybrid, and fully remote. The value also moved from `Company` to `Application`: remote mode describes the offer, not the company, since the same company can advertise one fully remote role and one hybrid role.
- Flyway migration `V4` performs the move safely, in this order: add the nullable `remote_mode` column to `applications`, backfill it from the company's old boolean with an `update ... from companies ... case when c.remote then 'FULL' else 'NONE' end`, then set it `not null` with a `check` constraint listing the three allowed values, and only then drop the old unique constraint, add a new one on `(name, city)`, and drop the `remote` column. Add, copy, constrain, remove: the old column is never dropped before its data has been copied. PostgreSQL trap of the day: double quotes name a column or table, single quotes delimit a text value, so `'FULL'`, not `"FULL"`.
- The Java side mirrors the schema: `Company` loses the `remote` field, constructor parameter, accessor, and its place in `equals`/`hashCode`/`toString`/`summary`; `Application` gains a `remoteMode` field annotated `@Enumerated(EnumType.STRING)` and `@Column(name = "remote_mode", nullable = false)`, a constructor parameter guarded by `Objects.requireNonNull`, and a getter. The DTOs follow (`@NotNull RemoteMode remoteMode` in, `RemoteMode remoteMode` out), `CompanyRepository`'s derived query becomes `findByNameAndCity`, and the service reads `application.getRemoteMode()` instead of `company.remote()`. The compiler lists every place that still uses the old model, which is exactly what a typed refactor should do.
- `mvn compile` only compiles the main code, not the tests. The domain tests from Day 4 still built `Company` with three arguments and `Application` without the new parameter; `mvn test-compile` is the command that surfaces those errors without running the suite.
- Proof, not assumptions: after restarting, Flyway applied V4, Hibernate validated the schema, existing applications came back with `"remoteMode": "FULL"` (data preserved through the move), and creating an application with `"remoteMode": "PARTIAL"` returned 201, the case that did not exist before. PowerShell trap, again: a JSON body inlined in a curl command gets split on spaces and quotes before curl sees it; writing the body to a file and sending it with `--data-binary "@body.json"` removes the whole class of problems.
- Access simplified by decision: this is a personal application with a single user, so the ADMIN/USER split from Day 8 was removed rather than kept as decoration. The method-based `hasRole("ADMIN")` rules and the `JwtAuthenticationConverter` are gone; health, login, and Swagger stay public, and everything else simply requires authentication. The important half of the change: the seeded demo `user` account had to go too, otherwise "any authenticated user can write" would have turned a known demo password into full access to real data. `DataInitializer` no longer creates it, and Flyway migration `V5` deletes the row that already existed (`delete from users where username = 'user'`). Not creating an account and removing the existing one are two different operations. The `role` column and `Role` enum stay for now; a possible future evolution is per-account data, where each user only sees their own applications.
- Tests describe the new behaviour: the old "USER role gets 403 on write" test became "an authenticated user can write", proven by a POST with an invalid body returning 400 (validation reached, security passed) instead of 403. The `jwt()` post-processor no longer needs simulated authorities, and the 401-without-token and public-login tests are unchanged, because authentication is still what protects the data.
- Unreadable JSON now gets a proper error: an empty, truncated, or malformed body fails before validation, when Spring tries to turn JSON into a DTO, raising `HttpMessageNotReadableException`. A dedicated handler in `GlobalExceptionHandler` returns the usual `ErrorResponse` shape with status 400 and a generic message ("Corps de requête invalide ou illisible"). Generic on purpose: the parser's internal detail (character positions, Java classes) belongs in logs, not in an API response. Copying the validation handler and only changing the annotation does not work: the method needs a name, the parameter type must match the annotation, and `getBindingResult()`/`getFieldErrors()` do not exist on this exception, since no DTO could be built at all.
- Swagger can now present the token: a `bearerAuth` security scheme (HTTP bearer, JWT format) declared in `OpenApiConfig`, and `@SecurityRequirement(name = "bearerAuth")` on `ApplicationController` only, so the documentation tells the truth about which endpoints are protected. Swagger UI shows an Authorize button and padlocks on the application endpoints, and protected calls can be tried from the interface instead of curl.
