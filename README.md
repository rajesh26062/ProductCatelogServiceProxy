# ProductCatelogServiceProxy

A focused Java/Spring Boot REST service that exposes a product catalog through a stable API. It supports two explicit modes:

- `storage`: persists products through Spring Data JPA.
- `fakestore`: proxies product reads and simulated writes to a configurable FakeStore-compatible API.

The repository spelling `Catelog` is retained to preserve the existing public URL and references.

The project's own source is licensed under [MIT](LICENSE). Third-party dependencies retain their own licenses; see [the resolved license audit](docs/DEPENDENCY_LICENSE_AUDIT.md). No bundled JAR is prepared for publication.

## Verified stack

- Java 17
- Spring Boot 3.3.0
- Spring Web, Spring Validation and Spring Data JPA
- H2 for synthetic demo/test storage
- MySQL Connector/J for optional environment-configured MySQL
- Maven Wrapper 3.9.6
- JUnit 5, Spring Boot Test, MockMvc and `MockRestServiceServer`

## Project structure

- `src/main/java/.../Controllers/` — product HTTP endpoints and response mapping.
- `src/main/java/.../Srevices/` — storage and FakeStore implementations of the product service interface (existing package spelling retained).
- `src/main/java/.../Clients/` — FakeStore HTTP client and provider DTOs.
- `src/main/java/.../Repositories/` and `Models/` — JPA persistence and domain model.
- `src/main/resources/` — default, demo H2, and optional MySQL configuration.
- `src/test/` — controller, service, client, and integration tests.
- `docs/` — architecture, test plan, API evidence, verification, and license review.
- `.github/workflows/ci.yml` — Java 17 Maven test and package workflow.

## Architecture

```text
Client -> ProductController -> iProductService
       -> storage: ProductRepo -> H2/MySQL
       -> fakestore: FakeStoreApiClient -> compatible HTTP API
       -> ProductResponse DTO
```

The selected mode is controlled by `CATALOG_SERVICE_MODE`, and exactly one implementation is created at startup. CategoryController currently has no active endpoints; category remains part of the product model only.

## Local setup

Prerequisite: Java 17. The default `demo` profile uses a file-backed H2 database under ignored `.runtime/`; `create-drop` resets its schema when the application stops. See [`.env.example`](.env.example) for environment-variable placeholders; export the values you need before starting the app.

```bash
./mvnw test
./mvnw spring-boot:run
```

For an isolated local run, set `JAVA_HOME` to a JDK 17 directory, `MVNW_CACHE_DIR` to a project-local wrapper cache, and pass `-Dmaven.repo.local=...` to `./mvnw`. The wrapper supports `MVNW_CACHE_DIR` so it need not use a user-level cache.

Storage mode is the default:

```bash
CATALOG_SERVICE_MODE=storage ./mvnw spring-boot:run
```

FakeStore mode:

```bash
CATALOG_SERVICE_MODE=fakestore \
FAKESTORE_BASE_URL=https://fakestoreapi.com \
./mvnw spring-boot:run
```

Optional MySQL mode requires explicit environment variables:

```bash
SPRING_PROFILES_ACTIVE=mysql \
MYSQL_JDBC_URL='jdbc:mysql://localhost:3306/catalog' \
MYSQL_USERNAME='catalog_user' \
MYSQL_PASSWORD='use-a-local-secret' \
./mvnw spring-boot:run
```

The MySQL profile uses `ddl-auto=validate`; schema mutation is not automatic for non-demo databases.

## API contract

| Method | Path | Success | Purpose |
|---|---|---:|---|
| GET | `/products` | 200 | List products |
| GET | `/products/{id}` | 200 | Get one product; ID must be positive |
| POST | `/products` | 201 | Create a product |
| PATCH | `/products/{id}` | 200 | Partially update a product; ID must be positive |

Example create request:

```json
{"title":"Demo keyboard","description":"Synthetic portfolio fixture","price":49.99,"imageUrl":"https://example.test/keyboard.png","category":"demo"}
```

Response shape:

```json
{"id":1,"title":"Demo keyboard","description":"Synthetic portfolio fixture","price":49.99,"imageUrl":"https://example.test/keyboard.png","category":"demo","rating":null}
```

Errors use `timestamp`, `status`, `error`, `message` and `path`. Missing storage records return `404`; invalid input returns `400`; unavailable FakeStore responses return `502`.

FakeStore create/update calls are provider-side simulated writes. They are not local database persistence.

## Testing

```bash
./mvnw test
./mvnw package
```

Final local `clean package` result: **15 unique tests passed, 0 failures, 0 errors, 0 skipped**. This includes both mode selections, H2 persistence through HTTP, validation, external mapping, simulated writes, sparse PATCH, and mocked downstream failures/timeouts. A separate AI-assisted loopback HTTP run passed **19/19 status checks** against the packaged JAR, synthetic H2, and a local FakeStore stub. Exact sanitized requests/responses are in [docs/API_CHECK_RESULTS.json](docs/API_CHECK_RESULTS.json). No live provider or MySQL was used.

The [merged master CI run](https://github.com/rajesh26062/ProductCatelogServiceProxy/actions/runs/52542374042) passed 15 tests and the package build. The local evidence and environment are recorded in [docs/LOCAL_VERIFICATION_REPORT.md](docs/LOCAL_VERIFICATION_REPORT.md).

## Known limitations

- FakeStore behavior depends on the configured provider.
- FakeStore writes are provider-simulated and are not durable local persistence; the response reflects the provider's reply.
- The demo H2 schema is reset on application shutdown.
- Category endpoints are not implemented.
- Authentication and authorization are intentionally out of scope.
- Git history contains a hardcoded demo database password. The owner confirmed it was never valid for or reused in a real system and accepted preserving history; see [the release-file review](docs/SECURITY_RELEASE_REVIEW.md). The value is not reproduced.

## Author

Rajesh Kishor Chaudhary — [GitHub @rajesh26062](https://github.com/rajesh26062) — rajeshtalks26@gmail.com
