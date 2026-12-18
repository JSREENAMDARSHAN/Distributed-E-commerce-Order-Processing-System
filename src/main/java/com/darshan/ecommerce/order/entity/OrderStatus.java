package com.darshan.ecommerce.order.entity;

public enum OrderStatus {

    PENDING,

    INVENTORY_RESERVED,

    PAYMENT_PROCESSING,

    CONFIRMED,

    FAILED,

    CANCELLED
}