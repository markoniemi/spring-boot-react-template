---
name: frontend
description: Use when working on the frontend module — React 19 + TypeScript + Vite UI, routing, OIDC authentication, react-query data fetching, react-hook-form + zod validation, react-bootstrap components, or Vitest tests under frontend/.
---

# Frontend

## Overview

React 19 + TypeScript SPA built with Vite. Maven (`frontend-maven-plugin`) runs `npm install` and `npm run build` and packages the result as a WebJar served by the backend.

## Project Map (frontend/)

- `src/main.tsx` — entry point, providers
- `src/App.tsx` — `AuthProvider` + router
- `src/context/oidcConfig.tsx` — OIDC client config (`frontend-client`, authority `http://localhost:9000`)
- `src/components/Content.tsx` — auth gate and route definitions
- `src/components/Navigation.tsx`
- `src/pages/` — route-level screens (`Items`, `ItemForm`)
- `src/services/http.ts` — fetch wrapper (`/api` base, bearer token, `ErrorDto` handling)
- `src/services/itemClient.ts` — resource API calls
- `src/types/` — TypeScript types mirroring backend DTOs
- `test/` — Vitest tests (`test/pages/*.test.tsx`, `test/setup.ts`)

## Development Workflow

```bash
cd frontend
npm install
npm run dev          # http://localhost:5173, proxies /api to :8080 and /oauth2 to :9000
npx vitest run       # tests once (npm test starts watch mode with coverage)
npm run compile      # type check
npm run lint
```

## Data Access

- `useQuery` / `useMutation` from `@tanstack/react-query` for all server state; no `useEffect` + `fetch`
- Stable `queryKey` arrays; `enabled` guard when required params or the token may be missing
- Mutations invalidate related query keys on success
- Never call `fetch` in components: add methods to a service module that uses `http.request`

## Auth and Routing

- `useAuth()` from `react-oidc-context`; token from `user?.access_token`, passed to service methods
- Routes live in `src/components/Content.tsx`; unknown routes `Navigate` to `/`
- Unauthenticated users get `signinRedirect()`

## Forms and Validation

- `react-hook-form` with `zodResolver` and a zod schema per form
- Show field errors from the schema; show API errors from the thrown `Error` message
- Keep types aligned with backend DTOs in `src/types/`

## Coding Conventions

- Function components and hooks only; `.tsx` for JSX; filename matches default export
- `PascalCase` components, `camelCase` functions, variables and hooks (`use` prefix)
- `const` by default; no `any` — use `unknown` and narrow; no `@ts-ignore` without reason
- Props, state and API responses typed with interfaces
- `react-bootstrap` components and Bootstrap utilities over custom CSS
- Semantic HTML, ARIA where needed
- Organize by feature when the app grows; avoid unnecessary dependencies

## React Rules

- Components pure; no side effects during render; never mutate props or state
- Hooks only at top level of components and custom hooks
- Derive values during render instead of syncing state with `useEffect`
- Complete `useEffect` dependency arrays; clean up subscriptions and timers
- Stable data IDs as list `key`s, never array indices
- Components tolerate StrictMode double invocation

## Testing

- Vitest + `@testing-library/react`, jsdom
- `userEvent` over `fireEvent`
- Mock `react-oidc-context` and service modules; fresh `QueryClient` with `retry: false`
- Assert what the user sees or can do, not implementation details
- Cover the happy path plus at least one loading or error state

## When Adding a Page

1. Create the component in `src/pages/`.
2. Add the route in `src/components/Content.tsx`.
3. Add service methods using `http.request` and types in `src/types/`.
4. Add a test in `test/pages/`.
