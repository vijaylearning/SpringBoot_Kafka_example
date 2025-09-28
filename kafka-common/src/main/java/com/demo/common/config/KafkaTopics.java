package com.demo.common.config;

public final class KafkaTopics {

    public static final String ORDER_EVENTS = "order-events";
    public static final String INVENTORY_EVENTS = "inventory-events";
    public static final String NOTIFICATION_EVENTS = "notification-events";
    public static final String ORDER_DLQ = "order-events-dlq";

    // Consumer Groups
    public static final String INVENTORY_GROUP = "inventory-group";
    public static final String NOTIFICATION_GROUP = "notification-group";

    private KafkaTopics() {
        // Utility class
    }
}