package com.demo.inventoryservice.service;

import com.demo.common.config.KafkaTopics;
import com.demo.common.model.InventoryEvent;
import com.demo.common.model.Order;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Service
public class OrderConsumer {

    private static final Logger logger = LoggerFactory.getLogger(OrderConsumer.class);

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private KafkaTemplate<String, InventoryEvent> kafkaTemplate;

    // Simple in-memory storage for processed orders (in production, use a database)
    private final Map<String, Order> processedOrders = new ConcurrentHashMap<>();

    @KafkaListener(topics = KafkaTopics.ORDER_EVENTS, 
                   groupId = KafkaTopics.INVENTORY_GROUP,
                   containerFactory = "kafkaListenerContainerFactory")
    public void consumeOrderEvent(@Payload Order order,
                                 @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                 @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                                 @Header(KafkaHeaders.OFFSET) long offset,
                                 ConsumerRecord<String, Order> consumerRecord,
                                 Acknowledgment acknowledgment) {

        logger.info("Received order event from topic '{}', partition: {}, offset: {}, order: {}",
                   topic, partition, offset, order);

        try {
            // Check if order was already processed (idempotent processing)
            if (processedOrders.containsKey(order.getOrderId())) {
                logger.warn("Order {} was already processed. Skipping.", order.getOrderId());
                return;
            }

            // Process the order based on status
            processOrder(order);

            // Mark as processed
            processedOrders.put(order.getOrderId(), order);

            logger.info("Successfully processed order: {}", order.getOrderId());

        } catch (Exception e) {
            logger.error("Error processing order {}: {}", order.getOrderId(), e.getMessage(), e);

            // Send to DLQ or implement retry logic
            sendToDLQ(order, e.getMessage());

        } finally {
            // Acknowledge the message
            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }
        }
    }

    private void processOrder(Order order) {
        logger.info("Processing order: {} for product: {}, quantity: {}", 
                   order.getOrderId(), order.getProductId(), order.getQuantity());

        boolean success = false;
        InventoryEvent inventoryEvent = new InventoryEvent(
            order.getOrderId(),
            order.getProductId(), 
            order.getQuantity(),
            "RESERVE"
        );
        inventoryEvent.setEventId(UUID.randomUUID().toString());

        // Process based on order status
        switch (order.getStatus()) {
            case "CREATED":
                success = inventoryService.reserveInventory(order.getProductId(), order.getQuantity());
                if (success) {
                    inventoryEvent.setStatus("SUCCESS");
                    inventoryEvent.setReason("Inventory reserved successfully");
                    logger.info("Inventory reserved successfully for order: {}", order.getOrderId());
                } else {
                    inventoryEvent.setStatus("FAILED");
                    inventoryEvent.setReason("Insufficient inventory");
                    logger.warn("Insufficient inventory for order: {}", order.getOrderId());
                }
                break;

            case "CANCELLED":
                success = inventoryService.releaseInventory(order.getProductId(), order.getQuantity());
                inventoryEvent.setEventType("RELEASE");
                if (success) {
                    inventoryEvent.setStatus("SUCCESS");
                    inventoryEvent.setReason("Inventory released for cancelled order");
                    logger.info("Inventory released for cancelled order: {}", order.getOrderId());
                } else {
                    inventoryEvent.setStatus("FAILED");
                    inventoryEvent.setReason("Failed to release inventory");
                }
                break;

            case "COMPLETED":
                success = inventoryService.consumeInventory(order.getProductId(), order.getQuantity());
                inventoryEvent.setEventType("CONSUME");
                if (success) {
                    inventoryEvent.setStatus("SUCCESS");
                    inventoryEvent.setReason("Inventory consumed for completed order");
                    logger.info("Inventory consumed for completed order: {}", order.getOrderId());
                } else {
                    inventoryEvent.setStatus("FAILED");
                    inventoryEvent.setReason("Failed to consume inventory");
                }
                break;

            default:
                logger.info("No inventory action required for order status: {}", order.getStatus());
                return; // Don't publish event for other statuses
        }

        // Publish inventory event
        publishInventoryEvent(inventoryEvent);

        // Simulate some processing time
        try {
            Thread.sleep(100); // 100ms processing time
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void publishInventoryEvent(InventoryEvent event) {
        try {
            kafkaTemplate.send(KafkaTopics.INVENTORY_EVENTS, event.getOrderId(), event);
            logger.info("Published inventory event: {}", event);
        } catch (Exception e) {
            logger.error("Failed to publish inventory event: {}, error: {}", event, e.getMessage());
        }
    }

    private void sendToDLQ(Order order, String errorMessage) {
        try {
            // In a real implementation, you might want to create a specific DLQ event type
            kafkaTemplate.send(KafkaTopics.ORDER_DLQ, order.getOrderId(), order);
            logger.info("Sent order to DLQ: {}, reason: {}", order.getOrderId(), errorMessage);
        } catch (Exception e) {
            logger.error("Failed to send order to DLQ: {}, error: {}", order.getOrderId(), e.getMessage());
        }
    }

    // Method to get processed orders (for demonstration/debugging)
    public Map<String, Order> getProcessedOrders() {
        return new ConcurrentHashMap<>(processedOrders);
    }

    public void clearProcessedOrders() {
        processedOrders.clear();
        logger.info("Cleared processed orders cache");
    }
}