# Local Release Checklist

- [x] Project-local Temurin Java 17 build and test execution recorded.
- [x] `mvnw test`: 15 unique tests passed in final suite; 0 failed/errors/skipped.
- [x] `mvnw clean package`: successful from clean `target`, same 15 tests passed.
- [x] Storage mode verified with synthetic H2 data.
- [x] FakeStore mode verified with a controlled local upstream and mocked tests.
- [x] Current source/configuration credential scan completed without finding hardcoded secret values.
- [x] Owner confirmed historical database, data and password were dummy/demo material, never valid or reused in a real system, and accepted preserving history.
- [x] Resolved 59 runtime and 36 test/build library license inventory completed.
- [x] Runtime files remain ignored.
- [x] Final diff and exact staging inventory prepared locally.
- [x] MIT license prepared for own source; project POM metadata set explicitly.
- [x] Source-only third-party license assessment completed; no binary is proposed.
- [ ] Binary redistribution notices and license review, if a binary release is later requested.
- [ ] Commit/push/PR approval received separately.

## Proposed source-only sequence after separate publishing approval

1. Stage only the paths in [STAGING_INVENTORY.md](STAGING_INVENTORY.md) and review the staged diff. Preserve existing history; no rewrite or force push.
2. Suggested commit messages:
   - `feat: complete product catalog proxy with validated storage and FakeStore modes` — implementation, configuration, tests, CI, wrapper, `.gitignore`, `pom.xml`, `LICENSE`, `LICENSES/Apache-2.0.txt`, and `THIRD_PARTY_NOTICES.md`.
   - `docs: record local QA evidence and resolved dependency licenses` — README and `docs/`.
3. Push the feature branch normally after separate approval. Verify hosted CI on that pushed source snapshot. Do not attach or publish the executable JAR.
4. Seek separate approval for any PR or merge. A binary release would require a new third-party notice and licensing review.
