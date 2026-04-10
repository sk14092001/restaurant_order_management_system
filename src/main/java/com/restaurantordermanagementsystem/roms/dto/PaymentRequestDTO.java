package com.restaurantordermanagementsystem.roms.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class PaymentRequestDTO {

    @NotNull(message = "Order ID is required")
    private UUID orderId;

    public PaymentRequestDTO() {
    }

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }
}