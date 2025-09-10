package com.sdkjdx.sk530_backend.service.impl;

import com.sdkjdx.sk530_backend.dto.CategoryDto;
import com.sdkjdx.sk530_backend.entity.Category;
import com.sdkjdx.sk530_backend.exception.ResourceNotFoundException;
import com.sdkjdx.sk530_backend.repository.CategoryRepository;
import com.sdkjdx.sk530_backend.repository.PostRepository;
import com.sdkjdx.sk530_backend.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final PostRepository postRepository;

    @Override
    @Transactional
    public Category createCategory(CategoryDto categoryDto) {
        if (categoryRepository.existsByName(categoryDto.getName())) {
            throw new IllegalArgumentException("分类名称 '" + categoryDto.getName() + "' 已存在");
        }
        Category category = new Category();
        category.setName(categoryDto.getName());
        category.setDescription(categoryDto.getDescription());
        return categoryRepository.save(category);
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }

    @Override
    @Transactional
    public Category updateCategory(Long id, CategoryDto categoryDto) {
        Category category = getCategoryById(id);

        if (!category.getName().equals(categoryDto.getName()) && categoryRepository.existsByName(categoryDto.getName())) {
            throw new IllegalArgumentException("分类名称 '" + categoryDto.getName() + "' 已存在");
        }

        category.setName(categoryDto.getName());
        category.setDescription(categoryDto.getDescription());
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        Category category = getCategoryById(id);
        if (postRepository.existsByCategoryId(id)) {
            throw new IllegalStateException("无法删除分类 '" + category.getName() + "'，因为它已被文章使用");
        }
        categoryRepository.delete(category);
    }
}
