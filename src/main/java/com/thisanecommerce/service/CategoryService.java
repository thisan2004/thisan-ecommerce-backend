package com.thisanecommerce.service;

import com.thisanecommerce.dto.CategoryResponse;
import com.thisanecommerce.entity.Category;
import com.thisanecommerce.exception.ResourceNotFoundException;
import com.thisanecommerce.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public CategoryResponse getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        return toResponse(category);
    }

    private CategoryResponse toResponse(Category category) {
        CategoryResponse res = new CategoryResponse();
        res.setId(category.getId());
        res.setName(category.getName());
        res.setSlug(category.getSlug());
        res.setDescription(category.getDescription());
        res.setActive(category.isActive());
        res.setChildren(Collections.emptyList());
        return res;
    }
}