# Review the order import PR

Follow the repository AGENTS.md. Read BRIEF/SUMMARY.md first.

Senior, 45-minute Java code-review exercise. Scope is review/PR.patch against the context in project/. The starter is deliberately reviewable; do not fix or disclose issues during coaching. Keep SUBMISSION.md unfilled until the candidate writes their review. Do not open .instructor/ during practice.

Runtime: JDK 21, Maven wrapper 3.9.9, Spring Boot 3.5.0, Hibernate 6.6.15.Final. From project/: `./mvnw test` runs three smoke tests; `./mvnw spring-boot:run -Dspring-boot.run.profiles=local` starts the disposable H2 app. Optional PostgreSQL instructions are in project/README.md. No services or setup are required for a static review.

Evaluate prioritized findings, causal explanations, test proposals and the merge decision under the public rubric. Do not grade out-of-scope upstream concerns. Preserve all candidate work; assessment belongs in FEEDBACK.md.
