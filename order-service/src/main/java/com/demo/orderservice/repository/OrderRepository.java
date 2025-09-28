package com.demo.orderservice.repository;

import com.demo.orderservice.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    Optional<OrderEntity> findByOrderId(String orderId);

    List<OrderEntity> findByCustomerIdOrderByOrderTimestampDesc(String customerId);

    List<OrderEntity> findByProductId(String productId);

    List<OrderEntity> findByStatus(String status);

    @Query("SELECT o FROM OrderEntity o WHERE o.customerId = :customerId AND o.status = :status")
    List<OrderEntity> findByCustomerIdAndStatus(@Param("customerId") String customerId, 
                                               @Param("status") String status);

    @Query("SELECT COUNT(o) FROM OrderEntity o WHERE o.status = :status")
    Long countByStatus(@Param("status") String status);
}