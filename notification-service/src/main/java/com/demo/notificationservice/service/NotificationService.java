package com.demo.notificationservice.service;

import com.demo.common.config.KafkaTopics;
import com.demo.common.model.InventoryEvent;
import com.demo.common.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @KafkaListener(topics = KafkaTopics.ORDER_EVENTS, groupId = KafkaTopics.NOTIFICATION_GROUP)
    public void handleOrderEvent(@Payload Order order,
                                @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                @Header(KafkaHeaders.OFFSET) long offset) {

        logger.info("Received order event from topic '{}', offset: {}, order: {}", topic, offset, order);

        try {
            sendOrderNotification(order);
        } catch (Exception e) {
            logger.error("Error sending notification for order {}: {}", order.getOrderId(), e.getMessage(), e);
        }
    }

    @KafkaListener(topics = KafkaTopics.INVENTORY_EVENTS, groupId = KafkaTopics.NOTIFICATION_GROUP)
    public void handleInventoryEvent(@Payload InventoryEvent inventoryEvent,
                                    @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                    @Header(KafkaHeaders.OFFSET) long offset) {

        logger.info("Received inventory event from topic '{}', offset: {}, event: {}", topic, offset, inventoryEvent);

        try {
            sendInventoryNotification(inventoryEvent);
        } catch (Exception e) {
            logger.error("Error sending inventory notification for event {}: {}", 
                        inventoryEvent.getEventId(), e.getMessage(), e);
        }
    }

    private void sendOrderNotification(Order order) {
        // Simulate email notification sending
        String notification = generateOrderNotification(order);

        // In a real implementation, you would use an email service
        logger.info("📧 EMAIL SENT: {}", notification);

        // Simulate processing time
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void sendInventoryNotification(InventoryEvent inventoryEvent) {
        // Only send notifications for failed inventory events
        if ("FAILED".equals(inventoryEvent.getStatus())) {
            String notification = generateInventoryNotification(inventoryEvent);

            // In a real implementation, you would use an email service
            logger.info("🚨 ALERT EMAIL SENT: {}", notification);
        }
    }

    private String generateOrderNotification(Order order) {
        switch (order.getStatus()) {
            case "CREATED":
                return String.format("Order Confirmation: Your order %s for %s has been placed successfully. Total: $%.2f", 
                                   order.getOrderId(), order.getProductId(), order.getTotalAmount());

            case "INVENTORY_RESERVED":
                return String.format("Order Update: Inventory has been reserved for your order %s", order.getOrderId());

            case "INVENTORY_INSUFFICIENT":
                return String.format("Order Issue: Unfortunately, we don't have enough inventory for your order %s. We'll notify you when it's available.", 
                                   order.getOrderId());

            case "COMPLETED":
                return String.format("Order Completed: Your order %s has been successfully completed and shipped!", order.getOrderId());

            case "CANCELLED":
                return String.format("Order Cancelled: Your order %s has been cancelled as requested.", order.getOrderId());

            default:
                return String.format("Order Update: Your order %s status has been updated to %s", order.getOrderId(), order.getStatus());
        }
    }

    private String generateInventoryNotification(InventoryEvent inventoryEvent) {
        return String.format("Inventory Alert: Failed to %s inventory for product %s (Order: %s). Reason: %s", 
                           inventoryEvent.getEventType().toLowerCase(), 
                           inventoryEvent.getProductId(), 
                           inventoryEvent.getOrderId(),
                           inventoryEvent.getReason());
    }
}