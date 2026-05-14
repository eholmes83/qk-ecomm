package com.echapps.categories.service;

import com.echapps.categories.dto.request.CategoryRequest;
import com.echapps.categories.dto.response.CategoryResponse;
import com.echapps.categories.model.Category;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Service-layer tests for CategoryServiceImpl.
 *
 * Each test runs inside a transaction (@TestTransaction) that is rolled back
 * after the test completes, keeping the in-memory H2 database clean between
 * cases without any manual teardown.
 */
@QuarkusTest
class CategoryServiceImplTest {

    @Inject
    CategoryService categoryService;

    // -------------------------------------------------------------------------
    // getCategories()
    // -------------------------------------------------------------------------

    @Test
    @TestTransaction
    void getCategories_whenTableIsEmpty_throwsRuntimeException() {
        // Table is empty at start of every rolled-back transaction
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> categoryService.getCategories());
        assertEquals("No categories found!", ex.getMessage());
    }

    @Test
    @TestTransaction
    void getCategories_whenCategoriesExist_returnsCategoryResponseWithContent() {
        Category c = new Category();
        c.categoryName = "Electronics";
        c.persist();

        CategoryResponse response = categoryService.getCategories();

        assertNotNull(response);
        assertFalse(response.content().isEmpty());
        assertEquals(1, response.content().size());
        assertEquals("Electronics", response.content().get(0).getCategoryName());
    }

    @Test
    @TestTransaction
    void getCategories_mapsAllFieldsIntoRequest() {
        Category c1 = new Category();
        c1.categoryName = "Books";
        c1.persist();

        Category c2 = new Category();
        c2.categoryName = "Sports";
        c2.persist();

        CategoryResponse response = categoryService.getCategories();

        assertEquals(2, response.content().size());
    }

    // -------------------------------------------------------------------------
    // createCategory()
    // -------------------------------------------------------------------------

    @Test
    @TestTransaction
    void createCategory_withNewName_persistsAndReturnsCategory() {
        CategoryRequest request = new CategoryRequest(null, "Books");

        Category created = categoryService.createCategory(request);

        assertNotNull(created);
        assertEquals("Books", created.getCategoryName());
        assertNotNull(created.id); // Panache auto-generates the id after persist()
    }

    @Test
    @TestTransaction
    void createCategory_withDuplicateName_throwsRuntimeException() {
        Category existing = new Category();
        existing.categoryName = "Books";
        existing.persist();

        CategoryRequest duplicate = new CategoryRequest(null, "Books");
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> categoryService.createCategory(duplicate));

        assertTrue(ex.getMessage().contains("Books"));
        assertTrue(ex.getMessage().contains("already exists"));
    }

    // -------------------------------------------------------------------------
    // updateCategory()
    // -------------------------------------------------------------------------

    @Test
    @TestTransaction
    void updateCategory_withValidId_updatesAndReturnsCategory() {
        Category existing = new Category();
        existing.categoryName = "OldName";
        existing.persist();

        CategoryRequest request = new CategoryRequest(null, "NewName");
        Category updated = categoryService.updateCategory(existing.id, request);

        assertNotNull(updated);
        assertEquals("NewName", updated.getCategoryName());
        assertEquals(existing.id, updated.id);
    }

    @Test
    @TestTransaction
    void updateCategory_withNonExistentId_throwsRuntimeException() {
        CategoryRequest request = new CategoryRequest(null, "NewName");

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> categoryService.updateCategory(9999L, request));

        assertTrue(ex.getMessage().contains("9999"));
        assertTrue(ex.getMessage().contains("not found"));
    }

    // -------------------------------------------------------------------------
    // deleteCategory()
    // -------------------------------------------------------------------------

    @Test
    @TestTransaction
    void deleteCategory_withValidId_deletesAndReturnsCategory() {
        Category existing = new Category();
        existing.categoryName = "ToDelete";
        existing.persist();
        Long id = existing.id;

        Category deleted = categoryService.deleteCategory(id);

        assertNotNull(deleted);
        assertEquals("ToDelete", deleted.getCategoryName());
        // Confirm it no longer exists in the DB within this transaction
        assertNull(Category.findById(id));
    }

    @Test
    @TestTransaction
    void deleteCategory_withNonExistentId_throwsRuntimeException() {
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> categoryService.deleteCategory(9999L));

        assertTrue(ex.getMessage().contains("9999"));
        assertTrue(ex.getMessage().contains("not found"));
    }
}
