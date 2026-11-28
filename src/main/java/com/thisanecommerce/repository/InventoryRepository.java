package com.thisanecommerce.repository;

import com.thisanecommerce.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByProductIdAndVariantId(Long productId, Long variantId);
    Optional<Inventory> findByProductIdAndVariantIsNull(Long productId);
    List<Inventory> findByProductId(Long productId);
    List<Inventory> findByAvailableQuantityLessThanEqual(Integer threshold);
}