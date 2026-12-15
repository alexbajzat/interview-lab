# Debug a slow support inbox

Follow the repository AGENTS.md. Read BRIEF/SUMMARY.md and exercise.json before coaching. Work only in this exercise. Keep the starter unsolved and preserve the candidate's edits on the attempt branch.

Use Java 21 with the Maven wrapper, Python 3.10+ and local PostgreSQL 14+ binaries. From project/ run `./mvnw -q test` and `python3 sql/plan.py`. The starter has four failing tests out of six and fails the SQL performance budget. See project/README.md for isolated runs.

Coach one question at a time. Allow 10 minutes for follow-ups distributed across the hour. Protect the SQL block. Discuss observed evidence before hints and respect the spoiler boundary. Keep work on the separate reporting query independent from the H2 service tests.
