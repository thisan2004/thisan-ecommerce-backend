package com.thisanecommerce.repository;

import com.thisanecommerce.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findBySlug(String slug);
    boolean existsByName(String name);
    boolean existsBySlug(String slug);
    List<Category> findByParentIsNullAndActiveTrueOrderByDisplayOrderAsc();
    List<Category> findByParentIdAndActiveTrueOrderByDisplayOrderAsc(Long parentId);
    List<Category> findByFeaturedTrueAndActiveTrueOrderByDisplayOrderAsc();
}