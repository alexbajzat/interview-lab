# Catalog service

The exercise branch contains the existing stock model, repository and V1 schema. The [exercise brief](../BRIEF/SUMMARY.md) links to the feature PR. Leave your review on that PR.

## Running the baseline

With JDK 21, run this from `project/` on `exercise/0001-review-order-import` to build the catalog and start it once against H2. It exits after initialization. The baseline has no order endpoints or service tests.

```sh
DB_URL='jdbc:h2:mem:catalog;MODE=PostgreSQL' ./mvnw clean verify spring-boot:run -Dspring-boot.run.arguments=--spring.main.web-application-type=none
```

## Running the proposed changes

Use a fresh checkout of `feature/0001-order-import` for all commands below. You can also review entirely on GitHub.

Use **JDK 21**. The included Maven wrapper pins **Maven 3.9.9**. Spring Boot's **3.5.0** parent pins the dependency graph, including Hibernate **6.6.15.Final**; Maven has no required lockfile here. First execution downloads Maven and dependencies. Windows can use `mvnw.cmd`.

From this directory:

```sh
./mvnw test
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Expected result on the feature branch is three passing service tests. The local app listens on port 8080, creates an ephemeral H2 database, and seeds COFFEE and TEA with 100 units each. Stop with Ctrl-C; restarting resets local data. Run tests before starting the timer if you want to use them during review. A static review is sufficient.

In another terminal:

```sh
curl -sS -H 'Content-Type: application/json' http://localhost:8080/orders/imports \
  --data '{"rows":[{"email":"buyer@example.test","lines":[{"sku":"COFFEE","quantity":2}]}]}'
curl -sS 'http://localhost:8080/orders?page=0&size=25'
```

The first call returns `{"accepted":1,"rejected":0}`. History contains that order and its line. These smoke calls do not cover all requirements. The email and password in local fixtures are synthetic.

## Optional PostgreSQL environment

The 45-minute exercise does not require Docker. With Docker Compose installed, the following starts a disposable PostgreSQL **16.9** container with no host data mount:

```sh
docker compose up -d --wait
./mvnw spring-boot:run
```

The default database credentials match this container. There is no production-data dependency. Stock must be seeded before making a successful import against PostgreSQL:

```sh
docker compose exec -T db psql -U orders -d orders -c "insert into stock (sku, available) values ('COFFEE', 100);"
```

Stop the app before removing its disposable database:

```sh
docker compose down
```

Local/H2 success alone does not establish PostgreSQL or deployment behavior.
