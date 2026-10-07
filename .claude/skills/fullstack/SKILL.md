---
name: fullstack
description: Use when a feature spans both the Spring Boot backend and the React frontend — designing an API contract, adding a resource end to end, or keeping backend DTOs and TypeScript types aligned.
---

# Full Stack Feature

**REQUIRED BACKGROUND:** the `backend` and `frontend` skills hold the per-module conventions.

## Workflow: backend first, then frontend

1. **Design the API contract** — URL, method, request/response DTOs, error cases.
2. **Backend** — entity → repository → service → mapper → DTO → controller → tests.
3. **Types** — TypeScript interface in `frontend/src/types/` matching the DTO exactly.
4. **Frontend** — service method using `http.request` → `useQuery` / `useMutation` → page → route → tests.
5. **Verify** — run the `test` skill; run `test-all` for the full flow (Docker and Chrome required).

## API Contract

- URL `/api/<resource>` (plural, kebab-case), `/api/<resource>/{id}`
- `GET` read, `POST` create, `PUT` update, `DELETE` delete
- Request DTOs carry Jakarta Validation annotations; responses are DTOs, never entities
- Errors: service throws standard Java exceptions; `GlobalExceptionHandler` maps them to `ErrorDto`:

```json
{ "message": "Validation failed", "errors": { "name": "must not be blank" } }
```

| Exception | Status |
|---|---|
| `MethodArgumentNotValidException`, `ConstraintViolationException` | 400, field errors in `errors` |
| `IllegalArgumentException` | 400 |
| anything else | 500 |

Add a handler to `GlobalExceptionHandler` when a feature needs another status (e.g. `NoSuchElementException` → 404).

## DTO ↔ TypeScript

| Java | TypeScript |
|---|---|
| `String` | `string` |
| `Long` / `Integer` | `number` |
| `Boolean` | `boolean` |
| `LocalDateTime` / `Instant` | `string` (ISO 8601) |
| `List<T>` | `T[]` |
| `Map<String, String>` | `Record<string, string>` |
| nullable field | `field?: Type` or `field: Type \| null` |

Change the DTO and its TypeScript type in the same change.

## Auth Pattern

```typescript
const { user } = useAuth();
const token = user?.access_token;

useQuery({
  queryKey: ['items', id],
  queryFn: () => itemClient.getItem(Number(id), token ?? ''),
  enabled: !!id && !!token,
});
```

Backend: JWT validated by the resource server configuration; no manual token parsing in controllers or services.

## Checklist: new endpoint

Backend
- [ ] Entity / repository changes
- [ ] DTO with validation annotations; MapStruct mapping
- [ ] Service method throws only standard exceptions; `@InterfaceLog`
- [ ] Controller method delegates to service
- [ ] Exception mapping in `GlobalExceptionHandler` covers new error cases
- [ ] Service unit test and controller test

Frontend
- [ ] Type in `src/types/` matches DTO
- [ ] Service method via `http.request`
- [ ] Query/mutation with `enabled` guard and cache invalidation
- [ ] Loading and error states rendered
- [ ] Component test for happy path and an error/loading state
