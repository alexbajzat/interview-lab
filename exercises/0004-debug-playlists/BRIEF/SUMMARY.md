# Debug the playlist editor

A user reports that a rejected batch still renamed one playlist. Fix that data loss risk, repair track insertion, and bring the library view within its SQL budget. Work at the Spring service and JPA layers using the supplied integration tests.

**0004-debug-playlists · Mid-level debugging · Java 21 · Spring Boot 3.5.3 · Hibernate · 30 minutes**

## 0–3 min · Reproduce

From [project/](../project/), run the passing control, then the suite. The Maven wrapper installs dependencies on first use. H2 runs in memory.

```sh
./mvnw -q -Dtest=PlaylistTest#validBatch test
./mvnw -q test
```

Expect one pass, two assertion failures and one error. Open [PlaylistTest](../project/src/test/java/lab/PlaylistTest.java) and [PlaylistService](../project/src/main/java/lab/PlaylistService.java). [Run one test with SQL logging](../project/README.md) to check your predictions.

## 3–12 min · Protect batch edits

Trace `rejectedBatch` from the external caller through each database operation. Explain why the first title persisted. Make `renameAll` atomic. Valid titles are trimmed. A blank title must throw `IllegalArgumentException` and an unknown ID must throw `NoSuchElementException`, even after a valid edit. Either failure must leave all titles unchanged. Add a regression test for a missing second ID.

## 12–19 min · Persist an append

Make `appendTrack` pass. Appending a track to an empty or populated playlist must persist exactly one new row belonging to that playlist, preserving existing tracks. Explain when the error surfaces and why inspecting the Java list alone could mislead you.

## 19–26 min · Measure reads

Predict the statement count for three playlists, then measure it. Return one summary per playlist in ascending ID order, including empty playlists with zero tracks. Use at most two SQL statements for 1–100 playlists with up to 20 tracks each. Keep associations lazy by default.

## 26–30 min · Debrief

Rerun the suite. In [SUBMISSION.md](../SUBMISSION.md), record each cause, the before/after SQL count and one tradeoff. Would the same rollback reasoning hold for a checked exception?

Keep the service API, schema constraints, JPA, statistics and existing assertions. Leave the tests outside transactions. HTTP, pagination and concurrent writers are out of scope.

**Scoring** · Correctness 30% · Diagnosis 30% · Tests and evidence 25% · Maintainability 5% · Communication 10%

Ask for one hint at a time or request a review when ready.
