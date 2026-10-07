# Claude Development Guidelines

This document provides development guidelines for this Spring Boot + React monolith template. Detailed coding conventions live in the skills under `.claude/skills/`.

## Quick Reference

- **Start here**: [README.md](../README.md) — Project overview, quick start, and structure
- **Requirements**: [docs/RequirementSpecification.md](../docs/RequirementSpecification.md)
- **Skills**: `backend`, `frontend`, `fullstack`, `review`, `test`, `test-all`

## IntelliJ MCP Tool Preferences

When working with this project, prefer IntelliJ IDE MCP tools (`mcp__idea__*`) over generic alternatives:

- **File operations**: Use `mcp__idea__read_file`, `mcp__idea__create_new_file` instead of Bash/generic Read/Write
- **Project navigation**: Use `mcp__idea__search_symbol`, `mcp__idea__search_text`, `mcp__idea__list_directory_tree` for code exploration
- **Building/testing**: Use `mcp__idea__build_project`, `mcp__idea__execute_run_configuration` instead of manual npm/Maven commands
- **Refactoring**: Use `mcp__idea__rename_refactoring` for safe renames across the project
- **Git operations**: Use `mcp__idea__git_status` to check repo state
- **Linting/diagnostics**: Use `mcp__idea__get_file_problems`, `mcp__idea__lint_files` for code quality checks
- **Debugging**: Use `mcp__idea__xdebug_*` tools for stepping through code when needed

IntelliJ MCP tools are aware of the project structure, dependencies, and IDE state, making them more reliable than shell-based alternatives.

## Architecture Overview

Monolithic application: the Spring Boot backend serves both the REST API and the React frontend. Maven modules:

- **auth-server** — Spring Authorization Server for development and tests (port 9000, `admin` / `admin`), built into the Docker image `auth-server:latest` by Jib during `package`
- **frontend** — React 19 + TypeScript + Vite SPA, built by `frontend-maven-plugin` and packaged as a WebJar
- **backend** — Spring Boot REST API and OAuth2 resource server (port 8080, `/api/**`), PostgreSQL with H2 for dev/tests; serves the WebJar

Stack: Spring Boot 3.5, Java 21, Spring Data JPA, MapStruct, Lombok, [interface-log](../../interface-log) for method call logging, react-query, react-hook-form + zod, react-oidc-context, react-bootstrap.

### Key Architectural Patterns

**Error Responses** — `GlobalExceptionHandler` (`@RestControllerAdvice`) maps exceptions to `ErrorDto { message, errors }`, where `errors` maps field names to messages. The frontend `http.request` throws `Error(message)` for non-2xx responses.

**Validation** — Jakarta Validation (`@Valid`, `@NotNull`, ...) on DTOs and service parameters; zod schemas with react-hook-form on the frontend.

**Development first** — the template is the starting point for new projects: keep code minimal and representative (one `Item` resource end to end) rather than feature-rich.

## Git Commit Messages

Commit messages use a **one-line format with semicolons** to separate concerns:

```
Brief action; additional change; optional note
```

**Examples:**
- `Add ErrorDto interface and enhance error handling in HTTP requests`
- `Update ItemControllerTest: switch from MockMvc to WebTestClient; enhance item retrieval test with ItemDto`

**Guidelines:**
- One line only — concise and scannable in git log
- Use semicolons to separate multiple logical changes
- Use imperative mood: "add", "fix", "refactor" (not "added", "fixed")
- Focus on **what changed and why**, not implementation details
- Capitalize first word
- No period at end

## Implementation Tasks

During implementation tasks (planning, coding, testing):
- **Do not commit** unless explicitly asked
- Work iteratively and validate completeness before committing
- Use feature branches for significant work
- Plan all changes upfront before execution
