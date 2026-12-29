# Risk-Based Test Plan

| Area | Scenarios |
|---|---|
| Controller contract | List/detail/create/patch and response mapping |
| Validation | Missing create fields, non-positive/missing IDs, negative and zero price, blank patch, malformed image URL |
| Storage and persistence | Repository save, missing row, create/read/patch/list through HTTP with synthetic H2 |
| Downstream mapping | External `image` and nested `rating` fields, simulated writes and sparse PATCH |
| Downstream failure | Timeout, 4xx/5xx, malformed and empty responses with mocks |
| Mode selection | Storage and FakeStore beans selected by property |

## AI-assisted local API checks

After Java is available, execute these against the local demo profile and label the evidence AI-assisted:

1. `GET /products` — expected `200` and JSON array.
2. `GET /products/0` — expected `400`.
3. `GET /products/999` — expected `404` when no record exists.
4. Valid `POST /products` — expected `201`.
5. `POST /products` with `{}` — expected `400`.
6. Partial `PATCH /products/{id}` — expected `200`.
7. Mocked FakeStore success — expected mapped response.
8. Mocked FakeStore failure — expected sanitized `502`.

## Executed evidence

- Final `./mvnw clean package` on project-local Temurin 17.0.21.1+2: 15 unique JUnit methods, 15 passed, 0 failed, 0 errors, 0 skipped. Six Surefire XML reports under ignored `target/surefire-reports/`. Test and package commands each ran the suite during development; these are repeated executions of the same methods, not additional unique tests.
- Packaged JAR against synthetic H2 and a local HTTP upstream: 19 AI-assisted cases, 19 expected statuses met. Response-field assertions also checked storage persistence and external rating/image mapping. Full sanitized request/response records: [API_CHECK_RESULTS.json](API_CHECK_RESULTS.json).
- First package and a sandboxed Mockito run were blocked by missing local Maven plugins and JVM agent attachment respectively; the approved project-local dependency download and offline test execution resolved those environment blockers.
- No human manual testing, live FakeStore call, real MySQL, or hosted CI run is claimed.
