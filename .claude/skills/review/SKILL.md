---
name: review
description: "Use when reviewing Java or TypeScript/React code or a diff in this project against its coding standards (Google Java Style, Spring patterns, React 19 + TypeScript conventions). Invoke with a file path or paste code to review."
---

# Code Review

Review the specified file against this project's standards. If no file specified, ask user which file to review.

## How to review

1. Read target file(s).
2. Check relevant checklist below.
3. Report findings grouped by severity:
   - **Must fix** — security, correctness, or hard project rules
   - **Should fix** — style or maintainability issues
   - **Consider** — optional improvements
4. For each finding: file path + line number, rule violated, one-line fix.
5. Brief summary paragraph.

Do NOT rewrite whole file. Propose targeted edits only.

---

## Java / Spring Boot checklist

### Style & Formatting
- [ ] Google Java Style, two-space indentation; clear names; no commented-out code; Javadoc only for public API

### Architecture
- [ ] Controllers delegate only; services contain business logic
- [ ] DTOs for all API input/output; MapStruct mapper for entity↔DTO conversion
- [ ] Constructor injection; no field `@Autowired`
- [ ] Config via `@Value` or `@ConfigurationProperties`, not hardcoded strings
- [ ] DTOs immutable (`@Value`); no conflicting Lombok annotations (`@Data` with `@Value`)

### Exceptions & Error Handling
- [ ] Services throw standard Java exceptions only; no `ResponseStatusException`
- [ ] HTTP mapping centralized in `GlobalExceptionHandler`, response body `ErrorDto`
- [ ] Missing resources not silently returned as empty 200 or wrong status

### Security & Validation
- [ ] `/api/**` requires authentication; role checks with `@PreAuthorize`
- [ ] Input validated with Jakarta Validation; validation conditions not inverted
- [ ] No sensitive data logged (check log statements and exception messages)

### Testing
- [ ] JUnit 5 + Mockito for unit tests; `@DataJpaTest` for repositories; WebTestClient for controllers
- [ ] `*IT` integration tests extend `IntegrationTestBase`
- [ ] Test names: `methodUnderTest` or `methodUnderTestWithStateUnderTestExpectedBehavior`
- [ ] JUnit 5 assertions

### Single Responsibility
- [ ] One reason to change per class/method
- [ ] Methods ≤ ~20 lines; no DRY violations

### Utility Libraries
- [ ] Apache Commons for null/empty checks and validation instead of manual conditionals

### Dependencies
- [ ] Check if dependencies have newer versions or are unmaintained (`mvn versions:display-dependency-updates`, Maven Central, GitHub activity)

---

## TypeScript / React checklist

### Types & Components
- [ ] No `any`; props, state and API responses typed; types match backend DTOs
- [ ] Functional components; `const` by default; filenames match exports

### Hooks & Data Fetching
- [ ] Hooks use `use` prefix; not called conditionally
- [ ] `useQuery` / `useMutation` for server state
- [ ] No direct `fetch` in components; HTTP via `http.request` in a service module
- [ ] Stable query keys; `enabled` guard when params or token may be missing; invalidation after mutations

### Auth & Routing
- [ ] Auth via `useAuth` from `react-oidc-context`; token from `user?.access_token`
- [ ] Routes in `src/components/Content.tsx`

### Forms & Validation
- [ ] `react-hook-form` with zod schema via `zodResolver`
- [ ] Field and API errors shown to the user

### Style & Accessibility
- [ ] `react-bootstrap` + Bootstrap utilities preferred over custom CSS
- [ ] Semantic HTML; ARIA where needed

### Testing
- [ ] Vitest + `@testing-library/react`
- [ ] `userEvent` over `fireEvent`
- [ ] Assert on what the user sees/can do, not implementation details

### Dependencies
- [ ] No unused or unnecessary packages; check for updates (`npm outdated`, npm registry, GitHub activity)
