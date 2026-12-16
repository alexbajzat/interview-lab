# Reconcile the daily shop closeout

Read the [assignment](../BRIEF/SUMMARY.md). This is a service module exercised through Spring Boot integration tests. No web server or separate installation is needed.

From this directory with JDK 21, run the suite or the focused test class.

```sh
./mvnw -q test
./mvnw -q -Dtest=CloseoutTest -Dspring.jpa.show-sql=true test
```

The wrapper uses Maven 3.9.9. First use needs Maven Central unless dependencies are cached. With a warm cache add `-o`. Each run starts a fresh in-memory H2 database in MySQL mode. Use the MySQL assumptions in the brief for production reasoning. H2 cannot establish InnoDB locking behavior or optimizer costs.

Expect green tests on both `exercise/0008-review-closeout` (individual receipts) and `feature/0008-closeout` (also one allocated payment). Inspect the diff even when the suite passes.
