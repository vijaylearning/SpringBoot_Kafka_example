package com.demo.inventoryservice.repository;

import com.demo.inventoryservice.entity.InventoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface InventoryRepository extends JpaRepository<InventoryEntity, Long> {

    Optional<InventoryEntity> findByProductId(String productId);

    @Query("SELECT i FROM InventoryEntity i WHERE i.availableQuantity > 0")
    List<InventoryEntity> findAvailableProducts();

    @Query("SELECT i FROM InventoryEntity i WHERE i.availableQuantity < :threshold")
    List<InventoryEntity> findLowStockProducts(@Param("threshold") Integer threshold);

    @Query("SELECT SUM(i.totalQuantity) FROM InventoryEntity i")
    Long getTotalInventoryCount();

    @Query("SELECT SUM(i.reservedQuantity) FROM InventoryEntity i")
    Long getTotalReservedCount();
}