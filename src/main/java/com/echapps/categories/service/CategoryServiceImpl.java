package com.echapps.categories.service;

import com.echapps.categories.dto.request.CategoryRequest;
import com.echapps.categories.dto.response.CategoryResponse;
import com.echapps.categories.model.Category;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class CategoryServiceImpl implements CategoryService {

    @Inject
    ObjectMapper objectMapper;

    public CategoryResponse getCategories() {
        List<Category> categories = Category.listAll();

        if (categories.isEmpty()) {
            throw new RuntimeException("No categories found!");
        }

        return new CategoryResponse(
                categories.stream()
                        .map(c -> objectMapper.convertValue(c, CategoryRequest.class))
                        .toList()
        );
    }

    @Override
    public Category createCategory(CategoryRequest categoryRequest) {
        Category existingCategory = Category.findByName(categoryRequest.getCategoryName());

        if (existingCategory != null) {
            throw new RuntimeException("Category with name " + categoryRequest.getCategoryName() + " already exists.");
        }

        Category createdCategory = new Category();
        createdCategory.categoryName = categoryRequest.getCategoryName();
        createdCategory.persist();

        return createdCategory;
    }

    @Override
    public Category updateCategory(Long categoryId, CategoryRequest categoryRequest) {
        Category categoryToUpdate = Category.findById(categoryId);

        if (categoryToUpdate == null) {
            throw new RuntimeException("Category with id " + categoryId + " not found.");
        }

        categoryToUpdate.setCategoryName(categoryRequest.getCategoryName());
        categoryToUpdate.persist();

        return categoryToUpdate;
    }

    @Override
    public Category deleteCategory(Long categoryId) {
        Category categoryToDelete = Category.findById(categoryId);

        if (categoryToDelete == null) {
            throw new RuntimeException("Category with id " + categoryId + " not found.");
        }

        categoryToDelete.delete();
        return categoryToDelete;
    }
}
