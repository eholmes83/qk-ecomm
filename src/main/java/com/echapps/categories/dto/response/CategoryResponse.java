package com.echapps.categories.dto.response;

import com.echapps.categories.dto.request.CategoryRequest;

import java.util.List;

public record CategoryResponse (
        List<CategoryRequest> content
) {
}
