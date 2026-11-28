package com.thisanecommerce.repository;

import com.thisanecommerce.entity.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    List<InventoryTransaction> findByInventoryIdOrderByCreatedAtDesc(Long inventoryId);
    List<InventoryTransaction> findByProductIdOrderByCreatedAtDesc(Long productId);
}