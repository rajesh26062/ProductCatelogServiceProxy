# Credential and Release-File Review

## Historical demo credential

The affected path is `src/main/resources/application.properties`. Commit `a4bbc195df55` introduced a hardcoded **database password** in that tracked file; later history, including the current `master` HEAD `c9fcc8d`, inherited it. The value is intentionally omitted. The current working copy replaces it with a blank demo password or environment-provided MySQL value. The old value remains in Git history.

**Owner clarification:** The historical database, data and credential were dummy/demo material. The credential was never valid for or reused in a real system. The owner accepts preserving existing Git history and does not authorize a rewrite or force push. This clarification supersedes the earlier provisional assessment that treated the value as a real credential. No rotation or revocation is required for this dummy value. No history rewrite, database access or credential change was performed.

## Current proposed source release

The proposed release files were scanned without printing values. The current `application-demo.properties` password is blank; the MySQL profile uses an environment placeholder. The README's MySQL example is explicitly synthetic. No private key, cloud access key, bearer token, actual secret assignment, binary JAR, log, database file or runtime archive was found among tracked plus proposed new files. The only email found is the owner's approved public contact in the README. The source tree includes no `.env` file.

Ignored `.local-tools/`, `.runtime/` and `target/` contain local JDK/Maven artifacts, logs, temporary files, synthetic databases and the built JAR; they are excluded by `.gitignore` and from the proposed staging list. The CI workflow builds a package but has no artifact-upload or deployment step. No Git staging or publication occurred.

## Gate

The historical demo finding is documented and accepted by the owner. The credential gate is cleared for **source-only release preparation**. Publication still requires separate approval for staging, commits and a normal feature-branch push. A binary release requires its own third-party notice review; no binary is proposed.
