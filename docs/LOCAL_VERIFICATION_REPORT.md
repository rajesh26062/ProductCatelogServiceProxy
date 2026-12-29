# Local Verification Report — 2026-12-29

## Starting point and containment

The attached Work task was idle and had stopped after local implementation because Java was unavailable. This checkout remained on `feature/product-catalog-proxy-polish`; `HEAD` and `master` were both `c9fcc8d2efe2e50601e86a45c5aa637ae2f7f894`. Existing uncommitted work was preserved. Process listing was disallowed by the environment, so prior process activity could not be independently proven; the old task status was idle. No Git metadata writes, staging, commits, pushes, or GitHub writes were made.

Temurin 17.0.21.1+2 for macOS Apple Silicon was downloaded from the official Adoptium release into ignored `.local-tools/`. Its SHA-256 matched official Adoptium API metadata: `2a88ccb044a8fb00957be93245da6357c11b55717511509d147cbcc5d93b2109`. Maven Wrapper distribution, dependencies, logs, temp files and synthetic databases stayed in ignored project folders. No system install or global configuration was changed.

## Automated build and tests

| Command | Final result | Unique tests | Passed | Failed | Errors | Skipped |
|---|---|---:|---:|---:|---:|---:|
| `./mvnw test` | Success | 15 | 15 | 0 | 0 | 0 |
| `./mvnw clean package` | Success; executable JAR built | Same 15 rerun | 15 | 0 | 0 | 0 |

Both commands used command-local `JAVA_HOME`, `MVNW_CACHE_DIR`, `TMPDIR`, and `-Dmaven.repo.local` pointing inside this checkout. Six Surefire XML reports under ignored `target/surefire-reports/` confirm the final counts. Logs: ignored `.runtime/logs/maven-test-final-15.log` and `.runtime/logs/maven-clean-package-final.log`. The two commands are repeat executions of the same 15 methods, not 30 unique tests. The baseline before portable Java was 0 executed. Intermediate compiler, mock-server ordering, and sandbox agent failures were fixed or resolved and are not final failures.

## AI-assisted HTTP checks

The clean-built JAR was run in storage mode with synthetic H2 and in FakeStore mode against a local loopback HTTP stub. There were 19/19 expected status matches; selected response fields were also asserted. Exact sanitized requests, bodies, expected/actual statuses and responses are in [API_CHECK_RESULTS.json](API_CHECK_RESULTS.json). Storage create/read/patch/list persisted during the process. External image/rating fields mapped correctly. Controlled 500, malformed body, empty body and read timeout returned sanitized 502. FakeStore writes were stubbed simulations only. App and stub processes were terminated; no listener remained on their test ports.

## Confirmed defects fixed during continuation

1. `ProductController` used bean getters on a Java record, preventing compilation; changed to record accessors.
2. The default HTTP transport rejected real PATCH; configured Spring's JDK HTTP request factory while keeping bounded timeouts.
3. External PATCH serialized absent fields as null; omitted null DTO fields.
4. Null upstream list bodies were treated as successful empty lists; they now raise an upstream failure while a valid `[]` remains successful.
5. Optional PATCH text accepted whitespace-only values and image URLs were unchecked; added validation and a regression test.

## Release state

CI YAML is locally reviewed for Java 17, Maven Wrapper, tests and package; hosted CI has not run. No live FakeStore, real MySQL, third-party mutations, or human manual testing occurred. The current configuration uses blank or environment-provided database passwords. The owner later confirmed that the historical password at `a4bbc195df55` in `src/main/resources/application.properties` was dummy/demo material, never valid or reused in a real system, and accepted preserving history. [MIT](../LICENSE) is prepared for this project's own source, and the [resolved dependency audit](DEPENDENCY_LICENSE_AUDIT.md) covers 59 runtime plus 36 test/build libraries. A bundled JAR is excluded from publication and would need a separate third-party notice review. Current source/runtime inventory and proposed staging allowlist are in [STAGING_INVENTORY.md](STAGING_INVENTORY.md). The local source-only release is ready for a separate publishing approval; no staging or GitHub write has occurred.
