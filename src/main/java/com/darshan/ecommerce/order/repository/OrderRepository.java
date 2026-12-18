package com.darshan.ecommerce.order.repository;

import com.darshan.ecommerce.order.entity.Order;
import com.darshan.ecommerce.order.entity.OrderStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {

    List<Order> findByCustomerId(UUID customerId);

    List<Order> findByStatus(OrderStatus status);

    Optional<Order> findByIdAndCustomerId(
            UUID orderId,
            UUID customerId
    );
}