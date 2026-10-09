# Review Findings

Findings from reviewing the template while setting up the Claude configuration. Nothing here has been fixed yet.

## Must fix

### 1. `updateItem` name check is inverted

`backend/src/main/java/com/example/backend/service/ItemService.java:40`

```java
Validate.isTrue(itemRepository.findByName(item.getName()) != null, "existing.item.name");
```

The update only passes when an item with the new name *already exists*, so renaming an item to a new, unique name fails with 400. Flipping the condition to `== null` is not enough either: saving an item without changing its name would then be rejected.

**Fix:** reject only when another item has the name, e.g. `existing == null || existing.getId().equals(id)`, and add service tests for rename, unchanged name and duplicate name.

### 2. Generic exception handler can throw itself and leaks internals

`backend/src/main/java/com/example/backend/dto/ErrorDto.java:16-18`, `GlobalExceptionHandler.java:35`

`ErrorDto.of(Exception)` builds `Map.of(className, e.getMessage())`. `Map.of` rejects `null` values, so any exception without a message (e.g. a bare `NullPointerException`) makes the 500 handler throw a new `NullPointerException`. The 500 body also returns the exception class name and message to the client.

**Fix:** for unhandled exceptions return a fixed message (`"Internal server error"`) without the exception details; log the details only.

### 3. Duplicate constraint violations on one property crash the handler

`backend/src/main/java/com/example/backend/dto/ErrorDto.java:38`

`Collectors.toMap` without a merge function throws `IllegalStateException` when two violations share a property path (e.g. `@NotBlank` and `@Size` on the same field). The 400 response becomes a 500.

**Fix:** pass a merge function, e.g. `(first, second) -> first + ", " + second`.

## Should fix

### 4. Missing item returns 400 instead of 404

`backend/src/main/java/com/example/backend/controller/ItemController.java:35`, `ItemService.java` `updateItem`

Not-found cases throw `IllegalArgumentException`, which `GlobalExceptionHandler` maps to 400.

**Fix:** throw `NoSuchElementException` and map it to 404 in `GlobalExceptionHandler` (as in dynamic-form).

### 5. `ItemDto` combines `@Data` and `@Value`

`backend/src/main/java/com/example/backend/dto/ItemDto.java:6-8`

`@Data` generates setters while `@Value` makes fields `private final`; the combination is contradictory and `@AllArgsConstructor` is already implied by `@Value`.

**Fix:** keep only `@Value` (convention: immutable DTOs).

### 6. No method-level authorization

`/api/**` is only `authenticated()` in `SecurityConfig`; there is no `@PreAuthorize` anywhere although the conventions call for it. Any authenticated user can create, update and delete every item.

**Fix:** enable method security and add `@PreAuthorize` with role checks to controller methods, or document that the template intentionally uses authentication only.

### 7. Error format differs from dynamic-form

The template uses its own `ErrorDto { message, errors }`, while dynamic-form uses RFC 7807 `ProblemDetail` with an `errors` extension wired into react-hook-form field errors. The frontend `http.request` only surfaces `message`; field errors from the backend are not shown on the form.

**Fix:** port dynamic-form's `ProblemDetail` handling to keep both projects consistent.

## Consider

### 8. Own auth-server module instead of oauth2-server

The template has its own `auth-server` module (`auth-server:latest` image, `admin` / `admin`) and `TestcontainersConfig` starts a plain `GenericContainer` bound to fixed port 9000. dynamic-form uses the shared [oauth2-server](https://github.com/markoniemi/oauth2-server) image and `OAuth2Container` from `auth-server-testcontainers`.

**Fix:** decide whether the template should switch to oauth2-server and `OAuth2Container`, which would remove the `auth-server` module and the fixed-port binding.

### 9. Bolt starter leftovers

- `.bolt/` (`config.json`, `prompt` — mentions Tailwind and lucide, which the template does not use)
- `@supabase/supabase-js` and `lucide-react` in `frontend/package.json`, not imported anywhere in `frontend/src`
- `"name": "vite-react-typescript-starter"` in `frontend/package.json`

### 10. Frontend served from a versioned WebJar path

`backend/src/main/java/com/example/backend/config/WebConfig.java:16` hardcodes `webjars/frontend/1.0.0/`, so every frontend version bump breaks static resource serving.

**Fix:** port dynamic-form commit `fc1dcca`:
- `frontend/pom.xml`: package the build output into `classpath:/static/` instead of the WebJar path; remove the assembly plugin
- `backend/pom.xml`: remove `webjars-locator-core`
- `WebConfig`: drop the versioned resource handler and the `/` forward (Spring Boot serves `static/index.html` automatically); keep only the client-side route fallback if needed
- `SecurityConfig`: remove the `/webjars/**` permit
- Update `.claude/CLAUDE.md`, the `frontend` skill and README, which describe WebJar packaging

### 11. Hardcoded CORS origins

`SecurityConfig.corsConfigurationSource()` hardcodes `localhost` origins. Move them to configuration properties so deployments can override them.

### 12. Replace selenium frontend tests with playwright tests

Use dynamic-form frontend test as an example.

### 13. Add toDtoList in ItemMapper

Add toDtoList in ItemMapper and use it in controller.

### 14. Improve frontend unit tests

Look at unit tests in dynamic-form. Add withContent and withUser and withMockNavigate helpers.

### 15. Reduce dependencies

Remove obsolete dependencies and remove dependencies that come from other dependencies.

### 16. Create plan for updating dependencies and plugins

Frontend plugin is outdated. Jar and assembly plugins will be removed when frontend packaging is changed.