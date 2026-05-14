package com.echapps.categories.exceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pure JUnit 5 unit tests for CategoryNotFoundException.
 * No Quarkus context needed — constructor logic only.
 */
class CategoryNotFoundExceptionTest {

    @Test
    void defaultConstructor_createsInstanceWithNoMessage() {
        CategoryNotFoundException ex = new CategoryNotFoundException();
        assertNotNull(ex);
        assertNull(ex.getMessage());
    }

    @Test
    void threeArgConstructor_formatsMessageCorrectly() {
        CategoryNotFoundException ex =
                new CategoryNotFoundException("Category", "name", "Electronics");

        assertEquals("Category not found with name : 'Electronics'", ex.getMessage());
    }

    @Test
    void threeArgConstructor_storesResourceName() {
        CategoryNotFoundException ex =
                new CategoryNotFoundException("Product", "sku", "ABC123");

        assertTrue(ex.getMessage().startsWith("Product not found"));
    }

    @Test
    void threeArgConstructor_isInstanceOfRuntimeException() {
        CategoryNotFoundException ex =
                new CategoryNotFoundException("Category", "name", "Electronics");

        assertInstanceOf(RuntimeException.class, ex);
    }

    @Test
    void fourArgConstructor_formatsMessageFromFieldNameAndField() {
        CategoryNotFoundException ex =
                new CategoryNotFoundException("Category", "42", "name", "Books");

        // Message pattern uses fieldName + field, NOT fieldId
        assertEquals("Category not found with name : 'Books'", ex.getMessage());
    }

    @Test
    void fourArgConstructor_isInstanceOfRuntimeException() {
        CategoryNotFoundException ex =
                new CategoryNotFoundException("Category", "1", "name", "Books");

        assertInstanceOf(RuntimeException.class, ex);
    }
}
