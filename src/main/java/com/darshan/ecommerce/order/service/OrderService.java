package com.darshan.ecommerce.order.service;

import com.darshan.ecommerce.order.dto.CreateOrderRequest;
import com.darshan.ecommerce.order.dto.OrderItemRequest;
import com.darshan.ecommerce.order.dto.OrderItemResponse;
import com.darshan.ecommerce.order.dto.OrderResponse;

import com.darshan.ecommerce.order.entity.Order;
import com.darshan.ecommerce.order.entity.OrderItem;

import com.darshan.ecommerce.order.exception.ResourceNotFoundException;
import com.darshan.ecommerce.order.repository.OrderRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {

        validateCurrency(request.currency());
        validateDuplicateProducts(request.items());

        Order order = new Order(
                request.customerId(),
                request.currency()
        );

        for (OrderItemRequest itemRequest : request.items()) {

            OrderItem item = new OrderItem(
                    itemRequest.productId(),
                    itemRequest.quantity(),
                    itemRequest.unitPrice()
            );

            order.addItem(item);
        }

        order.calculateTotalAmount();

        validateOrderTotal(order.getTotalAmount());

        Order savedOrder = orderRepository.save(order);

        return mapToResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + orderId
                ));

        return mapToResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByCustomerId(UUID customerId) {

        return orderRepository.findByCustomerId(customerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private void validateCurrency(String currencyCode) {

        try {
            Currency.getInstance(currencyCode);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Unsupported currency code: " + currencyCode
            );
        }
    }

    private void validateDuplicateProducts(List<OrderItemRequest> items) {

        Set<UUID> productIds = new HashSet<>();

        for (OrderItemRequest item : items) {

            if (!productIds.add(item.productId())) {
                throw new IllegalArgumentException(
                        "Duplicate product ID found: " + item.productId()
                );
            }
        }
    }

    private void validateOrderTotal(BigDecimal totalAmount) {

        if (totalAmount.precision() > 19 || totalAmount.scale() > 2) {
            throw new IllegalArgumentException(
                    "Order total exceeds the supported monetary precision"
            );
        }
    }

    private OrderResponse mapToResponse(Order order) {

        List<OrderItemResponse> itemResponses = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getProductId(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCurrency(),
                itemResponses,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}