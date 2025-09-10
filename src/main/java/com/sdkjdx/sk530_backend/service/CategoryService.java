package com.sdkjdx.sk530_backend.service;

import com.sdkjdx.sk530_backend.dto.CategoryDto;
import com.sdkjdx.sk530_backend.entity.Category;
import java.util.List;

public interface CategoryService {
    Category createCategory(CategoryDto categoryDto);
    List<Category> getAllCategories();
    Category getCategoryById(Long id);
    Category updateCategory(Long id, CategoryDto categoryDto);
    void deleteCategory(Long id);
}
