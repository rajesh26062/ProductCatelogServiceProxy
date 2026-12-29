# Resolved Dependency and License Audit

## Evidence and scope

The actual clean-built Spring Boot JAR contains **59 runtime libraries**. The final Surefire classpath adds **36 test/build-only libraries**. The complete 95-coordinate inventory, resolved version, scope, license name, license URL and metadata source is [RESOLVED_DEPENDENCY_LICENSES.csv](RESOLVED_DEPENDENCY_LICENSES.csv). [RESOLVED_RUNTIME_LIBRARIES.txt](RESOLVED_RUNTIME_LIBRARIES.txt) independently lists the 59 packaged filenames.

The inventory was derived from `BOOT-INF/lib/` in the built JAR and the final Surefire `java.class.path`, then matched to POM files in the project-local Maven repository. Parent POM license declarations were followed when an artifact POM had no direct declaration. Spring Boot's packaged `spring-boot-jarmode-tools` JAR is absent from the test classpath but contains its own Apache-2.0 `LICENSE.txt` and `NOTICE.txt`; it is included as the 59th runtime library. **No coordinate lacks license metadata**, but POM metadata is a license assertion, not proof that every redistribution condition has been satisfied. No dependency binary is tracked in this proposed source release.

## Source-license assessment

The owner-authorized [MIT LICENSE](../LICENSE) covers this project's own source and documentation. The project `pom.xml` explicitly declares MIT so the Spring Boot parent POM's metadata does not imply that the owner's code is Apache-licensed. An MIT source release containing dependency declarations and test code is appropriate on the evidence reviewed. Dependencies downloaded by a user retain their individual licenses; the MIT file does not relicense them. The checked-in Maven Wrapper script and properties retain their Apache-2.0 headers. [THIRD_PARTY_NOTICES.md](../THIRD_PARTY_NOTICES.md) identifies those files and [LICENSES/Apache-2.0.txt](../LICENSES/Apache-2.0.txt) provides the license text.

This assessment is limited to **source publication**. No built JAR, vendored dependency JAR, database or generated runtime file is proposed for publication. The owner has confirmed the historical database password was dummy/demo material and accepted preserving history; see [SECURITY_RELEASE_REVIEW.md](SECURITY_RELEASE_REVIEW.md).

## Actual runtime license families and redistribution review

| Family seen in resolved runtime POMs | Examples | If a bundled binary is distributed later |
|---|---|---|
| Apache-2.0 | Spring Boot, Spring Framework, Jackson | Keep license text and applicable copyright/NOTICE attributions. [Apache section 4](https://www.apache.org/licenses/LICENSE-2.0.html) describes redistribution conditions. |
| MIT and BSD-3-Clause | SLF4J, ANTLR | Retain required copyright and license notices with redistributed copies. |
| MPL 2.0 or EPL 1.0 | H2 2.2.224 | H2's [official license page](https://www.h2database.com/html/license.html) calls for a license and liability disclaimer with a binary that includes H2. No H2 source was modified here. |
| EPL/EDL, sometimes with an alternative license | Jakarta, JAXB, AspectJ | Select and preserve the applicable alternative, license text and attribution; check each coordinate in the CSV. [EPL 2.0](https://www.eclipse.org/legal/epl-2.0/) is one relevant primary text. |
| LGPL 2.1 or later, or EPL/LGPL alternative | Hibernate ORM, Logback | Retain library terms and notices and review the distribution/linking obligations for the chosen license. Do not relabel these libraries MIT. |
| GPLv2 with Universal FOSS Exception | MySQL Connector/J 8.3.0 | The optional driver is **inside the built JAR** even though local checks use H2. Review [Connector/J's published license](https://github.com/mysql/mysql-connector-j/blob/release/8.x/LICENSE) and the exception against the intended distribution before any binary release. |

The built JAR inspection found embedded license files in 42 of 59 nested libraries and embedded NOTICE files in 40 of 59. Seventeen nested libraries lack an embedded license file, including H2, MySQL Connector/J and Hibernate ORM, so nested JAR metadata alone is insufficient for a future binary notice bundle. A future binary release needs a complete third-party license/notice package, selected dual-license alternatives, attribution/disclaimer checks, and review of the MySQL driver exception. Removing the unused MySQL driver from a later binary could reduce that review, but no dependency was removed in this source-preparation task.

## Publication decision for this audit

- **MIT for own source:** prepared and appropriate for source-only publication, subject to separate publishing approval.
- **Third-party source notices:** Maven Wrapper Apache headers remain; no third-party binaries are proposed for source publication.
- **Bundled JAR redistribution:** not approved or prepared. Its notice and license package remains a separate task if binary distribution is ever requested.
