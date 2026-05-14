package com.echapps.categories.dto.request;


public class CategoryRequest {
    public Long id;
    public String categoryName;

    public CategoryRequest() {
    }

    public CategoryRequest(Long id, String categoryName) {
        this.id = id;
        this.categoryName = categoryName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    @Override
    public String toString() {
        return "CategoryRequest{" +
                "id=" + id +
                ", categoryName='" + categoryName + '\'' +
                '}';
    }
}
