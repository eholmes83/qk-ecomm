package com.echapps.categories.resource;

import com.echapps.categories.model.Category;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.UserTransaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * REST-layer integration tests for CategoryResource.
 *
 * Runs against the full Quarkus stack (real H2, real CDI, real JAX-RS).
 * Each test uses UserTransaction to clean the table before it runs so
 * tests are fully isolated from each other.
 *
 * Note: HTTP-initiated transactions happen on a server thread and cannot
 * be rolled back from the test thread, so UserTransaction is used for
 * explicit setup / teardown instead of @TestTransaction.
 */
@QuarkusTest
class CategoryResourceTest {

    @Inject
    UserTransaction userTransaction;

    @BeforeEach
    void cleanDatabase() throws Exception {
        userTransaction.begin();
        Category.deleteAll();
        userTransaction.commit();
    }

    // -------------------------------------------------------------------------
    // GET /api/v1/categories
    // -------------------------------------------------------------------------

    @Test
    void getCategories_whenTableIsEmpty_returns500() {
        given()
                .when().get("/api/v1/categories")
                .then()
                .statusCode(500);
    }

    @Test
    void getCategories_whenCategoriesExist_returns200WithContent() throws Exception {
        userTransaction.begin();
        Category c = new Category();
        c.categoryName = "Electronics";
        c.persist();
        userTransaction.commit();

        given()
                .when().get("/api/v1/categories")
                .then()
                .statusCode(200)
                .body("content", hasSize(1))
                .body("content[0].categoryName", equalTo("Electronics"));
    }

    @Test
    void getCategories_returnsAllCategories() throws Exception {
        userTransaction.begin();
        Category c1 = new Category();
        c1.categoryName = "Books";
        c1.persist();

        Category c2 = new Category();
        c2.categoryName = "Sports";
        c2.persist();
        userTransaction.commit();

        given()
                .when().get("/api/v1/categories")
                .then()
                .statusCode(200)
                .body("content", hasSize(2));
    }

    // -------------------------------------------------------------------------
    // POST /api/v1/categories
    // -------------------------------------------------------------------------

    @Test
    void createCategory_withValidBody_returns201WithCategory() {
        given()
                .contentType("application/json")
                .body("{\"categoryName\": \"Clothing\"}")
                .when().post("/api/v1/categories")
                .then()
                .statusCode(201)
                .body("categoryName", equalTo("Clothing"))
                .body("id", notNullValue());
    }

    @Test
    void createCategory_withDuplicateName_returns500() throws Exception {
        userTransaction.begin();
        Category existing = new Category();
        existing.categoryName = "Clothing";
        existing.persist();
        userTransaction.commit();

        given()
                .contentType("application/json")
                .body("{\"categoryName\": \"Clothing\"}")
                .when().post("/api/v1/categories")
                .then()
                .statusCode(500);
    }

    // -------------------------------------------------------------------------
    // PUT /api/v1/categories/{categoryId}
    // -------------------------------------------------------------------------

    @Test
    void updateCategory_withValidId_returns200WithUpdatedCategory() throws Exception {
        userTransaction.begin();
        Category existing = new Category();
        existing.categoryName = "OldName";
        existing.persist();
        Long id = existing.id;
        userTransaction.commit();

        given()
                .contentType("application/json")
                .body("{\"categoryName\": \"NewName\"}")
                .when().put("/api/v1/categories/" + id)
                .then()
                .statusCode(200)
                .body("categoryName", equalTo("NewName"))
                .body("id", equalTo(id.intValue()));
    }

    @Test
    void updateCategory_withNonExistentId_returns500() {
        given()
                .contentType("application/json")
                .body("{\"categoryName\": \"NewName\"}")
                .when().put("/api/v1/categories/9999")
                .then()
                .statusCode(500);
    }

    // -------------------------------------------------------------------------
    // DELETE /api/v1/categories/{categoryId}
    // -------------------------------------------------------------------------

    @Test
    void deleteCategory_withValidId_returns200WithDeletedCategory() throws Exception {
        userTransaction.begin();
        Category existing = new Category();
        existing.categoryName = "ToDelete";
        existing.persist();
        Long id = existing.id;
        userTransaction.commit();

        given()
                .when().delete("/api/v1/categories/" + id)
                .then()
                .statusCode(200)
                .body("categoryName", equalTo("ToDelete"));
    }

    @Test
    void deleteCategory_withNonExistentId_returns500() {
        given()
                .when().delete("/api/v1/categories/9999")
                .then()
                .statusCode(500);
    }

    @Test
    void deleteCategory_removesEntityFromDatabase() throws Exception {
        userTransaction.begin();
        Category existing = new Category();
        existing.categoryName = "GoneAfterDelete";
        existing.persist();
        Long id = existing.id;
        userTransaction.commit();

        // Delete via REST
        given()
                .when().delete("/api/v1/categories/" + id)
                .then()
                .statusCode(200);

        // Confirm it's gone
        given()
                .when().delete("/api/v1/categories/" + id)
                .then()
                .statusCode(500); // second delete → not found
    }
}
