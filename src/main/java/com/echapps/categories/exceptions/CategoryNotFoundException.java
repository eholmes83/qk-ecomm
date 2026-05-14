package com.echapps.categories.exceptions;

public class CategoryNotFoundException extends RuntimeException {
    String resourceName = "Category";
    String fieldId;
    String fieldName;
    String field;

    public CategoryNotFoundException() {
    }

    public CategoryNotFoundException(String resourceName, String fieldName, String field) {
        super(String.format("%s not found with %s : '%s'", resourceName, fieldName, field));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.field = field;
    }

    public CategoryNotFoundException(String resourceName, String fieldId, String fieldName, String field) {
        super(String.format("%s not found with %s : '%s'", resourceName, fieldName, field));
        this.resourceName = resourceName;
        this.fieldId = fieldId;
        this.fieldName = fieldName;
    }

}
