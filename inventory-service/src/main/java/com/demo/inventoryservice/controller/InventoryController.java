package com.demo.inventoryservice.controller;

import com.demo.inventoryservice.entity.InventoryEntity;
import com.demo.inventoryservice.service.InventoryService;
import com.demo.inventoryservice.service.OrderConsumer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "*")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private OrderConsumer orderConsumer;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllInventory() {
        List<InventoryEntity> inventory = inventoryService.getAllInventory();

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("data", inventory);
        response.put("count", inventory.size());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<Map<String, Object>> getProductInventory(@PathVariable String productId) {
        Map<String, Object> response = new HashMap<>();

        Optional<InventoryEntity> inventory = inventoryService.getInventory(productId);
        if (inventory.isPresent()) {
            response.put("status", "success");
            response.put("data", inventory.get());
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            response.put("message", "Product not found");
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/low-stock")
    public ResponseEntity<Map<String, Object>> getLowStockProducts(
            @RequestParam(defaultValue = "10") Integer threshold) {

        List<InventoryEntity> lowStockProducts = inventoryService.getLowStockProducts(threshold);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("data", lowStockProducts);
        response.put("threshold", threshold);
        response.put("count", lowStockProducts.size());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{productId}/add-stock")
    public ResponseEntity<Map<String, Object>> addStock(
            @PathVariable String productId,
            @RequestParam Integer quantity) {

        Map<String, Object> response = new HashMap<>();

        try {
            inventoryService.addStock(productId, quantity);

            response.put("status", "success");
            response.put("message", "Stock added successfully");
            response.put("productId", productId);
            response.put("quantityAdded", quantity);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", e.getMessage());

            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createProduct(
            @RequestParam String productId,
            @RequestParam Integer initialQuantity) {

        Map<String, Object> response = new HashMap<>();

        try {
            InventoryEntity inventory = inventoryService.createProduct(productId, initialQuantity);

            response.put("status", "success");
            response.put("message", "Product created successfully");
            response.put("data", inventory);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", e.getMessage());

            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/processed-orders")
    public ResponseEntity<Map<String, Object>> getProcessedOrders() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("data", orderConsumer.getProcessedOrders());
        response.put("count", orderConsumer.getProcessedOrders().size());

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/processed-orders")
    public ResponseEntity<Map<String, String>> clearProcessedOrders() {
        orderConsumer.clearProcessedOrders();

        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Processed orders cache cleared");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "inventory-service");
        return ResponseEntity.ok(response);
    }
}