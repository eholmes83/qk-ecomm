package com.echapps.categories.service;

import com.echapps.categories.dto.request.CategoryRequest;
import com.echapps.categories.dto.response.CategoryResponse;
import com.echapps.categories.model.Category;

public interface CategoryService {

    CategoryResponse getCategories();
    Category createCategory(CategoryRequest categoryRequest);
    Category updateCategory(Long categoryId, CategoryRequest categoryRequest);
    Category deleteCategory(Long categoryId);

}
