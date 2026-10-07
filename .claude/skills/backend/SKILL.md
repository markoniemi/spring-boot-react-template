---
name: backend
description: Use when working on the backend module — Spring Boot REST controllers, services, JPA entities and repositories, DTOs, MapStruct mappers, security configuration, exception handling, or backend tests.
---

# Backend

## Overview

`backend` is a Spring Boot 3.5 REST API and OAuth2 resource server. It validates JWTs issued by the `auth-server` module and serves the frontend WebJar.

## Technology Stack

- Spring Boot 3.5, Java 21
- Spring Web, Spring Security OAuth2 Resource Server, Spring Data JPA (Hibernate)
- PostgreSQL (default), H2 (`dev` and `test` profiles)
- MapStruct, Lombok, Apache Commons Lang, interface-log (`@InterfaceLog`)
- Tests: JUnit 5, Mockito, `@DataJpaTest`, WebTestClient, Testcontainers, Selenium

## Project Structure

```
backend/src/main/java/com/example/backend/
  controller/   # REST controllers, GlobalExceptionHandler
  service/      # business logic
  repository/   # Spring Data JPA repositories
  entity/       # JPA entities
  dto/          # API DTOs, ErrorDto
  mapper/       # MapStruct mappers
  config/       # SecurityConfig, WebConfig
backend/src/main/resources/application.yaml, application-dev.yaml, application-test.yaml
backend/src/test/java/com/example/backend/
  IntegrationTestBase.java          # @SpringBootTest + Testcontainers auth server + Selenium
  config/TestcontainersConfig.java  # auth-server:latest container on port 9000
  e2e/                              # Selenium page objects and FrontendIT
```

## Development Workflow

Run from the repository root.

```bash
mvn -pl auth-server spring-boot:run                          # auth server on :9000
mvn -pl backend spring-boot:run -Dspring-boot.run.profiles=dev  # API on :8080 with H2
mvn -pl backend -am test                                     # unit tests
mvn verify                                                   # + integration tests (Docker, Chrome)
```

## Coding Conventions

- Google Java Style, two-space indentation
- **DTOs** for all API input and output; never expose entities. MapStruct mapper per entity
- **Immutability**: DTOs with Lombok `@Value`; configuration via `@ConfigurationProperties` or `@Value`
- **Injection**: constructor injection (`@RequiredArgsConstructor`); no field `@Autowired`
- **Controllers** under `@RequestMapping("/api/...")` only delegate; services hold business logic
- **Validation**: Jakarta Validation on DTOs (`@Valid` on `@RequestBody`) and service parameters
- **Errors**: services throw standard Java exceptions (`IllegalArgumentException`, Commons `Validate`); never `ResponseStatusException`. `GlobalExceptionHandler` maps them centrally to `ErrorDto`
- **Logging**: `@InterfaceLog` on controllers and services; SLF4J via Lombok `@Slf4j`; never log secrets
- **Security**: `/api/**` authenticated in `SecurityConfig`; use `@PreAuthorize` for role checks

## Clean Code and Effective Java

- One reason to change per class/method; methods ≈20 lines max; no duplication
- Intention-revealing names; comments only for *why*; Javadoc only for public API or complex logic
- Prefer composition over inheritance, interfaces over abstract classes, enums over constants
- Builders (`@Builder`) for many parameters; never `new` a dependency
- Validate parameters early; return empty collections or `Optional`, never `null`
- Favor standard exceptions; never swallow exceptions
- Use the standard library and Apache Commons instead of hand-rolled helpers

## Testing

- Unit tests: JUnit 5 + Mockito for services; WebTestClient for controllers
- Repository tests: `@DataJpaTest` with H2
- Integration/e2e tests (`*IT`): extend `IntegrationTestBase`; need Docker (`auth-server:latest`) and Chrome
- JUnit 5 assertions
- Test names: `methodUnderTest` or `methodUnderTestWithStateUnderTestExpectedBehavior` (e.g. `createItemWithExistingNameThrowsException`)

## Common Mistakes

- Running `mvn` inside `backend/` before the frontend artifact is installed — use `-pl backend -am` from the root
- Running ITs without the `auth-server:latest` image — build the root project (`mvn package` on `auth-server`) first
- Returning entities from controllers
- Mapping exceptions to HTTP statuses inside services
