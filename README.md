# sb-ecomm

A Quarkus-based REST API for e-commerce **category management**. It provides full CRUD operations for product categories backed by an H2 in-memory database via Hibernate ORM (Panache), with JSON serialization through Jackson.

---

## What This App Does

`sb-ecomm` exposes a set of REST endpoints to create, read, update, and delete product categories. It is a stateless JSON API designed to run as a standalone microservice.

### API Endpoints

Base URL (dev mode): `http://localhost:8080`

| Method | Path | Description | Success Status |
|--------|------|-------------|----------------|
| `GET` | `/hello` | Smoke test — returns a plain text greeting | `200 OK` |
| `GET` | `/api/v1/categories` | Returns all categories wrapped in a `CategoryResponse` | `200 OK` |
| `POST` | `/api/v1/categories` | Creates a new category from a `CategoryRequest` body | `201 Created` |
| `PUT` | `/api/v1/categories/{categoryId}` | Updates the name of an existing category by ID | `200 OK` |
| `DELETE` | `/api/v1/categories/{categoryId}` | Deletes a category by ID and returns the deleted entity | `200 OK` |

### Data Model

**`Category`** (JPA entity, table: `Category`)

| Field | Type | Constraint |
|-------|------|------------|
| `id` | `Long` | Primary key, auto-generated |
| `categoryName` | `String` | Must be unique |

### Request / Response DTOs

- **`CategoryRequest`** — input DTO with `id` (Long) and `categoryName` (String)
- **`CategoryResponse`** — output wrapper record containing a `content` list of `CategoryRequest` items

### Error Behavior

All errors currently surface as HTTP `500` (no global exception mapper is implemented yet). Known error messages:

| Scenario | Message |
|----------|---------|
| GET all — no categories exist | `No categories found!` |
| POST — duplicate `categoryName` | `Category with name <name> already exists.` |
| PUT / DELETE — ID not found | `Category with id <id> not found.` |

---

## Tech Stack

- **Java 21**
- **Quarkus 3.x**
- **Jakarta REST** (`quarkus-rest`)
- **Jackson JSON** (`quarkus-rest-jackson`)
- **Hibernate ORM with Panache** (`quarkus-hibernate-orm-panache`)
- **JDBC H2** (in-memory, `quarkus-jdbc-h2`)
- **JSON logging** (`quarkus-logging-json`)

---

## Running the Application

### Dev mode (live reload)

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_** Quarkus ships with a Dev UI available in dev mode only at <http://localhost:8080/q/dev/>.

### Run tests

```shell script
./mvnw test
```

Tests use `@QuarkusTest` with a real H2 database. The test suite covers service logic, REST endpoints, DTOs, and exception constructors (32 tests total).

---

## Packaging and Running the Application

Package the application:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it's not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

To build an _über-jar_:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The über-jar is runnable using `java -jar target/*-runner.jar`.

---

## Creating a Native Executable

```shell script
./mvnw package -Dnative
```

Or, without GraalVM installed locally, build in a container:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

Run the native binary with: `./target/sb-ecomm-1.0-SNAPSHOT-runner`

See the [Quarkus Maven Tooling guide](https://quarkus.io/guides/maven-tooling) for more details.

---

## Related Guides

- [REST](https://quarkus.io/guides/rest): Build RESTful web services using Jakarta REST (JAX-RS)
- [REST Jackson](https://quarkus.io/guides/rest#json-serialisation): Jackson JSON serialization for Quarkus REST
- [Hibernate ORM with Panache](https://quarkus.io/guides/hibernate-orm-panache): Active Record pattern for JPA entities
- [JDBC Driver — H2](https://quarkus.io/guides/datasource): Connect to the H2 database via JDBC
- [Logging JSON](https://quarkus.io/guides/logging#json-logging): JSON-formatted console logging
