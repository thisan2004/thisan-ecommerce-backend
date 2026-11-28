package com.thisanecommerce.repository;

import com.thisanecommerce.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySku(String sku);
    Optional<Product> findBySlug(String slug);
    boolean existsBySku(String sku);
    boolean existsBySlug(String slug);
    Page<Product> findByStatus(String status, Pageable pageable);
    Page<Product> findByCategoryIdAndStatus(Long categoryId, String status, Pageable pageable);
    Page<Product> findByNameContainingIgnoreCaseAndStatus(String name, String status, Pageable pageable);
    List<Product> findTop8ByFeaturedTrueAndStatus(String status);
    List<Product> findTop8ByTrendingTrueAndStatus(String status);
    List<Product> findTop8ByBestSellingTrueAndStatus(String status);
}