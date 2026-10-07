---
name: test-all
description: "Use when asked to run all tests — frontend unit tests, backend unit tests and backend integration/e2e tests — and report a summary."
---

Run frontend unit tests (Vitest), backend unit tests (surefire) and backend integration tests (failsafe), then report a summary of results.

Requirements: Docker running (Jib builds `auth-server:latest`, Testcontainers starts it) and Chrome installed (Selenium e2e tests).

Run from the repository root and build all modules: the `auth-server` image is built in its `package` phase, and `-pl backend -am` would skip it because the backend does not depend on it.

```bash
(cd frontend && npx vitest run 2>&1); mvn verify 2>&1 | grep -E "Tests run:|FAIL|ERROR|BUILD"
```

Before reporting, check that `backend/target/surefire-reports/*.txt` and `backend/target/failsafe-reports/*.txt` were modified by this run. If they are stale, say so and do not report the backend as passing.

After running, summarize:
- How many frontend tests passed / failed / skipped
- How many backend unit and integration tests passed / failed / skipped
- List any failing tests with their error messages
- If all tests pass, confirm with a single line
