package com.thisanecommerce.repository;

import com.thisanecommerce.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {
    List<ProductVariant> findByProductIdAndActiveTrue(Long productId);
    Optional<ProductVariant> findBySkuVariant(String skuVariant);
    boolean existsBySkuVariant(String skuVariant);
}