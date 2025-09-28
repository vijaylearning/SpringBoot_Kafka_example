package com.demo.orderservice.service;

import com.demo.common.config.KafkaTopics;
import com.demo.common.model.Order;
import com.demo.orderservice.entity.OrderEntity;
import com.demo.orderservice.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private KafkaTemplate<String, Order> kafkaTemplate;

    public Order createOrder(Order order) {
        // Generate unique order ID
        order.setOrderId(UUID.randomUUID().toString());
        order.setStatus("CREATED");

        logger.info("Creating order: {}", order);

        // Save to database
        OrderEntity entity = toEntity(order);
        OrderEntity savedEntity = orderRepository.save(entity);
        Order savedOrder = toModel(savedEntity);

        // Send to Kafka
        publishOrderEvent(savedOrder);

        return savedOrder;
    }

    public Page<Order> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable)
                .map(this::toModel);
    }

    public Optional<Order> getOrderById(String orderId) {
        return orderRepository.findByOrderId(orderId)
                .map(this::toModel);
    }

    public List<Order> getOrdersByCustomerId(String customerId) {
        return orderRepository.findByCustomerIdOrderByOrderTimestampDesc(customerId)
                .stream()
                .map(this::toModel)
                .collect(Collectors.toList());
    }

    public Order updateOrderStatus(String orderId, String status) {
        OrderEntity entity = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        entity.setStatus(status);
        OrderEntity savedEntity = orderRepository.save(entity);
        Order updatedOrder = toModel(savedEntity);

        // Publish status update event
        publishOrderEvent(updatedOrder);

        logger.info("Updated order status: {} -> {}", orderId, status);

        return updatedOrder;
    }

    private void publishOrderEvent(Order order) {
        logger.info("Publishing order event to topic '{}': {}", KafkaTopics.ORDER_EVENTS, order);

        CompletableFuture<SendResult<String, Order>> future = 
            kafkaTemplate.send(KafkaTopics.ORDER_EVENTS, order.getOrderId(), order);

        future.whenComplete((result, exception) -> {
            if (exception == null) {
                logger.info("Order event published successfully: {} with offset: {}", 
                           order.getOrderId(), result.getRecordMetadata().offset());
            } else {
                logger.error("Failed to publish order event for order: {}, error: {}", 
                           order.getOrderId(), exception.getMessage(), exception);
            }
        });
    }

    private OrderEntity toEntity(Order order) {
        OrderEntity entity = new OrderEntity();
        entity.setOrderId(order.getOrderId());
        entity.setProductId(order.getProductId());
        entity.setCustomerId(order.getCustomerId());
        entity.setQuantity(order.getQuantity());
        entity.setPrice(order.getPrice());
        entity.setOrderTimestamp(order.getOrderTimestamp());
        entity.setStatus(order.getStatus());
        return entity;
    }

    private Order toModel(OrderEntity entity) {
        Order order = new Order();
        order.setOrderId(entity.getOrderId());
        order.setProductId(entity.getProductId());
        order.setCustomerId(entity.getCustomerId());
        order.setQuantity(entity.getQuantity());
        order.setPrice(entity.getPrice());
        order.setOrderTimestamp(entity.getOrderTimestamp());
        order.setStatus(entity.getStatus());
        return order;
    }
}