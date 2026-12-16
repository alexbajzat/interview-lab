# Approve a repair estimate from a signed link

Read the [assignment](../BRIEF/SUMMARY.md). This is a service module exercised through Spring Boot integration tests. No web server or separate installation is needed.

From this directory with JDK 21, run the suite or the focused test class.

```sh
./mvnw -q test
./mvnw -q -Dtest=EstimateTest -Dspring.jpa.show-sql=true test
```

The wrapper uses Maven 3.9.9. First use needs Maven Central unless dependencies are cached. With a warm cache add `-o`. Each run starts a fresh in-memory H2 database in MySQL mode. Use the MySQL assumptions in the brief for production reasoning. H2 cannot establish InnoDB locking behavior or optimizer costs.

Expect green tests on both `exercise/0006-review-approvals` (desk edits) and `feature/0006-approvals` (also a matching link). Inspect the diff even when the suite passes.
