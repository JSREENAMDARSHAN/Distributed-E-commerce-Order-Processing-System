package com.darshan.ecommerce.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(

        @NotNull(message = "Customer ID is required")
        UUID customerId,

        @NotBlank(message = "Currency is required")
        @Pattern(
                regexp = "^[A-Z]{3}$",
                message = "Currency must be a three-letter uppercase ISO code"
        )
        String currency,

        @NotNull(message = "Order items are required")
        @Size(min = 1, max = 100,
                message = "An order must contain between 1 and 100 items")
        List<@Valid OrderItemRequest> items

) {
}