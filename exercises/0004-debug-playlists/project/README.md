# Playlist integration lab

Read the [brief](../BRIEF/SUMMARY.md). Use JDK 21. The Maven 3.9.9 wrapper downloads dependencies on the first run. The tests start Spring Boot 3.5.3 with Hibernate and an in-memory H2 database. No server, Docker or separate install is needed.

Run from this directory. On Windows use `mvnw.cmd` in place of `./mvnw`.

```sh
./mvnw -q -Dtest=PlaylistTest#validBatch test
./mvnw -q test
```

The control passes. In the untouched suite, `rejectedBatch` and `libraryBudget` fail assertions and `appendTrack` errors. Maven exits with status 1. See `target/surefire-reports/lab.PlaylistTest.txt` for the report.

To trace a single call, replace the method name as needed.

```sh
./mvnw -q -Dtest=PlaylistTest#rejectedBatch -Dspring.jpa.show-sql=true test
```

Each test reseeds three playlists. JDBC reads check committed data independently of Hibernate. For the library budget, count only the statements executed during `library()`. Schema creation and fixture inserts are outside that measurement. Run tests sequentially because they share the database and Hibernate statistics.
