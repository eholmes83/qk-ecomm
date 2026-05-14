# CLAUDE.md

## Project Overview
`qk-ecomm` is a Quarkus-based REST API for category management in an e-commerce context.

It currently provides:
- A simple hello endpoint for smoke testing.
- CRUD endpoints for categories (`create`, `read all`, `update`, `delete`).
- Persistence through Hibernate ORM (Panache) with an H2 in-memory database.

## Tech Stack
- Java 21
- Quarkus 3.x
- Jakarta REST (`quarkus-rest`)
- Jackson JSON (`quarkus-rest-jackson`)
- Hibernate ORM with Panache (`quarkus-hibernate-orm-panache`)
- JDBC H2 (`quarkus-jdbc-h2`)
- Maven build (`./mvnw`)

## Runtime and Data
- Database: H2 in-memory
- ORM entity: `Category`
- Table constraints: `categoryName` is unique
- Main persistence class: `CategoryRepository`
- Main business logic class: `CategoryServiceImpl`

## API Endpoints
Base app URL in dev mode: `http://localhost:8080`

- `GET /hello`
  - Returns a plain text greeting.

- `GET /api/v1/categories`
  - Returns all categories.
  - Response wrapper: `CategoryResponse`.

- `POST /api/v1/categories`
  - Creates a category from `CategoryRequest`.
  - Returns the created `Category`.

- `PUT /api/v1/categories/{categoryId}`
  - Updates category name by id.
  - Returns updated `Category`.

- `DELETE /api/v1/categories/{categoryId}`
  - Deletes category by id.
  - Returns deleted `Category`.

## Error Behavior (Current)
Current service logic throws runtime errors for:
- Missing category list (when no categories exist)
- Duplicate category name on create
- Missing category by id during update/delete

Notes:
- A `CategoryNotFoundException` type exists in code, but current service implementation mostly throws generic `RuntimeException` messages.

## Useful Commands
```bash
./mvnw quarkus:dev
./mvnw test
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar
```

## Prompt Template to Regenerate/Improve This Context
Use this prompt with Claude when you want an updated and richer context file:

```text
You are analyzing a Quarkus Java project. Generate a complete CLAUDE.md context file for day-to-day coding assistance.

Goals:
1) Explain what the application does in plain English.
2) Document architecture, key modules, and request flow.
3) List all API endpoints with method, path, request/response DTOs, status codes, and error cases.
4) Describe the data model, validation rules, and persistence approach.
5) Capture build, test, and local run commands.
6) Add a "Developer Notes" section with known issues, TODOs, and safe refactor opportunities.
7) Keep it accurate to the codebase only (no assumptions).

Instructions:
- Read `README.md`, `pom.xml`, `src/main/resources/application.properties`, and all files under `src/main/java` and `src/test/java`.
- If behavior is unclear, state uncertainty explicitly.
- Use concise Markdown with sections, bullets, and code fences.
- Include file references for key claims (path + symbol/class/method).
- End with a short "How to keep this file updated" checklist.

Output:
- Return only the final `CLAUDE.md` content.
```

---

## Test Coverage Audit

### ✅ Already Tested
| File | Method / Line | Test |
|------|--------------|------|
| `ExampleResource.java:13` | `hello()` → returns `"Hello from Quarkus REST"` | `ExampleResourceTest` |

---

### 🔴 Needs Tests — `CategoryServiceImpl.java`

| Method | Lines | Scenario | Priority |
|--------|-------|----------|----------|
| `getCategories()` | 21–23 | Empty list → throws `RuntimeException("No categories found!")` | HIGH |
| `getCategories()` | 25–29 | Categories exist → returns `CategoryResponse` with mapped list | HIGH |
| `createCategory()` | 36–38 | Duplicate name → throws `RuntimeException("...already exists")` | HIGH |
| `createCategory()` | 40–44 | Valid name → persists entity and returns `Category` | HIGH |
| `updateCategory()` | 51–53 | ID not found → throws `RuntimeException("...not found")` | HIGH |
| `updateCategory()` | 55–58 | Valid ID → mutates `categoryName`, persists, returns `Category` | HIGH |
| `deleteCategory()` | 65–67 | ID not found → throws `RuntimeException("...not found")` | HIGH |
| `deleteCategory()` | 69–70 | Valid ID → deletes entity, returns deleted `Category` | HIGH |

---

### 🔴 Needs Tests — `CategoryResource.java`

| Method | Lines | Scenario | Expected HTTP Status | Priority |
|--------|-------|----------|----------------------|----------|
| `getCategories()` | 24–29 | Happy path → categories exist | 200 + JSON body | HIGH |
| `getCategories()` | 24–29 | No categories → service throws | 500 (no handler yet) | MEDIUM |
| `createCategory()` | 33–39 | Valid body → created | 201 + entity JSON | HIGH |
| `createCategory()` | 33–39 | Duplicate name → service throws | 500 (no handler yet) | MEDIUM |
| `updateCategory()` | 44–49 | Valid ID + body | 200 + updated entity | HIGH |
| `updateCategory()` | 44–49 | Invalid ID → service throws | 500 (no handler yet) | MEDIUM |
| `deleteCategory()` | 54–60 | Valid ID | 200 + deleted entity | HIGH |
| `deleteCategory()` | 54–60 | Invalid ID → service throws | 500 (no handler yet) | MEDIUM |

---

### 🟡 Needs Tests — `CategoryNotFoundException.java`

| Constructor | Lines | What to verify |
|-------------|-------|---------------|
| `CategoryNotFoundException(String, String, String)` | 12–17 | Message format: `"Category not found with fieldName : 'field'"` |
| `CategoryNotFoundException(String, String, String, String)` | 19–24 | Same message pattern; `fieldId` stored correctly |

---

### 🟡 Needs Tests — `CategoryRequest.java`

| Method | Lines | What to verify |
|--------|-------|---------------|
| `CategoryRequest()` default constructor | 8–9 | Fields are null |
| `CategoryRequest(Long, String)` | 11–14 | Fields set correctly |
| `getId()` / `setId()` | 16–22 | Getter/setter round-trip |
| `getCategoryName()` / `setCategoryName()` | 24–30 | Getter/setter round-trip |
| `toString()` | 32–38 | Contains id and categoryName values |

---

### 🟢 Lower Priority / Skip

| File | Reason |
|------|--------|
| `CategoryResponse.java` | Java record — compiler-generated accessors, no custom logic |
| `CategoryRepository.java` | Extends `PanacheRepository` with no custom methods |
| `Category.findByName()` | Covered indirectly by service tests |
| `Category` getters/setters | Boilerplate — covered by service/resource tests |

---

### Test Implementation Plan

**Test files to create:**

| File | Type | Framework |
|------|------|-----------|
| `categories/service/CategoryServiceImplTest.java` | Service unit tests | `@QuarkusTest` + `@TestTransaction` + H2 |
| `categories/resource/CategoryResourceTest.java` | REST integration tests | `@QuarkusTest` + REST Assured + H2 |
| `categories/exceptions/CategoryNotFoundExceptionTest.java` | Pure unit tests | JUnit 5 only |
| `categories/dto/CategoryRequestTest.java` | Pure unit tests | JUnit 5 only |

---

## How to Keep This File Updated
- Re-run the prompt template after adding new endpoints, entities, or services.
- Update command snippets if Maven profiles, ports, or DB config change.
- Keep endpoint docs aligned with resource classes and DTOs.
- Add test coverage notes when introducing critical business logic.
