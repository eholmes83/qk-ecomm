package com.echapps.categories.resource;


import com.echapps.categories.dto.request.CategoryRequest;
import com.echapps.categories.dto.response.CategoryResponse;
import com.echapps.categories.model.Category;
import com.echapps.categories.service.CategoryService;
import io.netty.handler.codec.http.HttpResponseStatus;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/v1/categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoryResource {

    @Inject
    CategoryService categoryService;

    @GET
    public Response getCategories() {
        CategoryResponse allCategories = categoryService.getCategories();
        return Response
                .ok(allCategories)
                .build();
    }

    @POST
    @Transactional
    public Response createCategory(CategoryRequest categoryRequest) {
        Category createdCategory = categoryService.createCategory(categoryRequest);
        return Response
                .status(HttpResponseStatus.CREATED.code())
                .entity(createdCategory)
                .build();
    }

    @PUT
    @Path("/{categoryId}")
    @Transactional
    public Response updateCategory(@PathParam("categoryId") Long categoryId, CategoryRequest categoryRequest) {
        Category updatedCategory = categoryService.updateCategory(categoryId, categoryRequest);
        return Response
                .ok(updatedCategory)
                .build();
    }

    @DELETE
    @Path("/{categoryId}")
    @Transactional
    public Response deleteCategory(@PathParam("categoryId") Long categoryId) {
        Category existingCategory = categoryService.deleteCategory(categoryId);
        return Response
                .ok(existingCategory)
                .build();

    }
}
