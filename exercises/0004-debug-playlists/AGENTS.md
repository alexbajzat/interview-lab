# Debug the playlist editor

Follow the repository AGENTS.md. Read BRIEF/SUMMARY.md and exercise.json before coaching. Keep changes in this exercise on the attempt branch. Leave the candidate's implementation and tests untouched during coaching. Give hints only on request.

From project/ use Java 21 and the Maven 3.9.9 wrapper. Run `./mvnw -q -Dtest=PlaylistTest#validBatch test` to install dependencies and verify setup, then `./mvnw -q test`. Expect one pass, two failures and one error in the starter. No external database is needed.

This is a 30-minute mid-level Java debugging exercise covering service calls, persistence and SQL cost. Assess the published contract and evidence, accepting alternative implementations.
