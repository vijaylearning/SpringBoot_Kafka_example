package com.demo.inventoryservice.service;

import com.demo.inventoryservice.entity.InventoryEntity;
import com.demo.inventoryservice.repository.InventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class InventoryService {

    private static final Logger logger = LoggerFactory.getLogger(InventoryService.class);

    @Autowired
    private InventoryRepository inventoryRepository;

    @Value("${app.inventory.initial-stock:1000}")
    private Integer initialStock;

    @PostConstruct
    public void initializeInventory() {
        // Initialize with some sample products if database is empty
        if (inventoryRepository.count() == 0) {
            createProduct("LAPTOP-123", initialStock);
            createProduct("MOUSE-456", initialStock);
            createProduct("KEYBOARD-789", initialStock);
            createProduct("MONITOR-101", initialStock);
            createProduct("HEADPHONES-202", initialStock);

            logger.info("Inventory initialized with {} products, {} stock each", 5, initialStock);
        }
    }

    public boolean reserveInventory(String productId, Integer quantity) {
        logger.info("Attempting to reserve inventory for product: {}, quantity: {}", productId, quantity);

        Optional<InventoryEntity> optionalInventory = inventoryRepository.findByProductId(productId);

        if (optionalInventory.isEmpty()) {
            logger.warn("Product {} not found in inventory", productId);
            return false;
        }

        InventoryEntity inventory = optionalInventory.get();

        if (!inventory.canReserve(quantity)) {
            logger.warn("Insufficient inventory for product: {}. Available: {}, Requested: {}", 
                       productId, inventory.getAvailableQuantity(), quantity);
            return false;
        }

        try {
            inventory.reserve(quantity);
            inventoryRepository.save(inventory);

            logger.info("Successfully reserved {} units of product: {}. Available: {}, Reserved: {}", 
                       quantity, productId, inventory.getAvailableQuantity(), inventory.getReservedQuantity());
            return true;
        } catch (Exception e) {
            logger.error("Error reserving inventory for product: {}, error: {}", productId, e.getMessage());
            return false;
        }
    }

    public boolean releaseInventory(String productId, Integer quantity) {
        logger.info("Releasing inventory for product: {}, quantity: {}", productId, quantity);

        Optional<InventoryEntity> optionalInventory = inventoryRepository.findByProductId(productId);

        if (optionalInventory.isEmpty()) {
            logger.warn("Product {} not found in inventory", productId);
            return false;
        }

        try {
            InventoryEntity inventory = optionalInventory.get();
            inventory.release(quantity);
            inventoryRepository.save(inventory);

            logger.info("Successfully released {} units of product: {}", quantity, productId);
            return true;
        } catch (Exception e) {
            logger.error("Error releasing inventory for product: {}, error: {}", productId, e.getMessage());
            return false;
        }
    }

    public boolean consumeInventory(String productId, Integer quantity) {
        logger.info("Consuming inventory for product: {}, quantity: {}", productId, quantity);

        Optional<InventoryEntity> optionalInventory = inventoryRepository.findByProductId(productId);

        if (optionalInventory.isEmpty()) {
            logger.warn("Product {} not found in inventory", productId);
            return false;
        }

        try {
            InventoryEntity inventory = optionalInventory.get();
            inventory.consume(quantity);
            inventoryRepository.save(inventory);

            logger.info("Successfully consumed {} units of product: {}", quantity, productId);
            return true;
        } catch (Exception e) {
            logger.error("Error consuming inventory for product: {}, error: {}", productId, e.getMessage());
            return false;
        }
    }

    public Optional<InventoryEntity> getInventory(String productId) {
        return inventoryRepository.findByProductId(productId);
    }

    public List<InventoryEntity> getAllInventory() {
        return inventoryRepository.findAll();
    }

    public List<InventoryEntity> getLowStockProducts(Integer threshold) {
        return inventoryRepository.findLowStockProducts(threshold);
    }

    public InventoryEntity createProduct(String productId, Integer initialQuantity) {
        if (inventoryRepository.findByProductId(productId).isPresent()) {
            throw new IllegalArgumentException("Product already exists: " + productId);
        }

        InventoryEntity inventory = new InventoryEntity(productId, initialQuantity);
        InventoryEntity saved = inventoryRepository.save(inventory);

        logger.info("Created new product in inventory: {}", saved);
        return saved;
    }

    public void addStock(String productId, Integer quantity) {
        Optional<InventoryEntity> optionalInventory = inventoryRepository.findByProductId(productId);

        if (optionalInventory.isEmpty()) {
            createProduct(productId, quantity);
        } else {
            InventoryEntity inventory = optionalInventory.get();
            inventory.setTotalQuantity(inventory.getTotalQuantity() + quantity);
            inventory.setAvailableQuantity(inventory.getAvailableQuantity() + quantity);
            inventoryRepository.save(inventory);

            logger.info("Added {} units to product: {}. New total: {}", 
                       quantity, productId, inventory.getTotalQuantity());
        }
    }
}