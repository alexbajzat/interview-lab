# Review the order import PR

Read the repository AGENTS.md, docs/git-workflow.md and BRIEF/SUMMARY.md. This is a senior, 45-minute Java review. The starter branch `exercise/0001-review-order-import` holds the pre-change catalog. The candidate reviews `feature/0001-order-import` against that starter on GitHub. Preserve both branches and keep the submission blank during coaching.

Use JDK 21 and the Maven 3.9.9 wrapper from project/. For the catalog, run `DB_URL='jdbc:h2:mem:catalog;MODE=PostgreSQL' ./mvnw clean verify spring-boot:run -Dspring-boot.run.arguments=--spring.main.web-application-type=none`. For the proposed change, run `./mvnw test` and `./mvnw spring-boot:run -Dspring-boot.run.profiles=local` on the feature branch. Static review requires no setup.

For assessment follow docs/github-assessment.md on the latest main. Collect comments and reviews on the feature PR, verify findings against the reviewed revision and apply the brief’s rubric. Comments alone are sufficient. Keep feedback and practice changes on a separate attempt branch. Preserve the spoiler boundary during coaching.
