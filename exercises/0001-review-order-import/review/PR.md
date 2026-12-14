# PR #184 — Bulk order imports and order history

**Author description (claims to evaluate)**

Operations needs an import endpoint that continues after invalid rows. Each order has its own transaction so an invalid order should not undo its neighbors. The import summary reports accepted and rejected rows.

This also adds paginated order history with line details. The fetch join avoids loading lines one order at a time; the explicit count query supports totals. DTOs are built in the service before returning to the controller.

For larger imports, I enabled 50-statement JDBC batches and ordered inserts, and increased the connection pool so we can handle more parallel requests. During rollout Hibernate will manage the new tables; the migrations remain in the repository. SQL and bind logs should help investigate any launch issues.

**Author testing:** three H2-backed service tests pass. No production-sized or concurrent run has been supplied.

## Review boundaries

- `PR.patch` is the exact review diff (paths are relative to `project/`). All added Java files, configuration, migration, and tests are in scope.
- Existing unchanged context: application bootstrap, Maven dependencies, `Stock`, `StockRepository`, V1 migration, Compose file and `.gitignore`. Consider how new call sites use existing entities.
- `base-application.yml` is the previous default configuration. Other files shown as additions did not exist in the base.
- Wrapper files and README are exercise tooling, outside PR review scope. Review the source files for convenient line references; do not apply the patch over the already-updated project.
- H2 local/test profiles are convenience environments. Production facts and acceptance requirements are in the brief.
