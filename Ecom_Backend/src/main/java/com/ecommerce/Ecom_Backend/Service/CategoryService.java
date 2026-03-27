package com.ecommerce.Ecom_Backend.Service;

import com.ecommerce.Ecom_Backend.DTOs.Request.CategoryRequest;
import com.ecommerce.Ecom_Backend.DTOs.Response.CategoryResponse;

public interface CategoryService {
    CategoryResponse getAllCategories(Integer pageNumber,Integer pageSize);
    CategoryRequest createCategory(CategoryRequest category);
    CategoryRequest deleteCategory(Long categoryId);
    CategoryRequest updateCategory(Long categoryId,CategoryRequest categoryRequest);
}
