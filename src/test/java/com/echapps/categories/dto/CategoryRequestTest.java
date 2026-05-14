package com.echapps.categories.dto;

import com.echapps.categories.dto.request.CategoryRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pure JUnit 5 unit tests for CategoryRequest DTO.
 * No Quarkus context needed.
 */
class CategoryRequestTest {

    @Test
    void defaultConstructor_producesNullFields() {
        CategoryRequest req = new CategoryRequest();
        assertNull(req.getId());
        assertNull(req.getCategoryName());
    }

    @Test
    void parameterizedConstructor_setsFields() {
        CategoryRequest req = new CategoryRequest(1L, "Electronics");
        assertEquals(1L, req.getId());
        assertEquals("Electronics", req.getCategoryName());
    }

    @Test
    void setId_updatesId() {
        CategoryRequest req = new CategoryRequest();
        req.setId(42L);
        assertEquals(42L, req.getId());
    }

    @Test
    void setCategoryName_updatesName() {
        CategoryRequest req = new CategoryRequest();
        req.setCategoryName("Books");
        assertEquals("Books", req.getCategoryName());
    }

    @Test
    void toString_containsIdAndCategoryName() {
        CategoryRequest req = new CategoryRequest(7L, "Sports");
        String result = req.toString();
        assertTrue(result.contains("7"));
        assertTrue(result.contains("Sports"));
    }

    @Test
    void toString_withNullFields_doesNotThrow() {
        CategoryRequest req = new CategoryRequest();
        assertDoesNotThrow(req::toString);
    }
}
