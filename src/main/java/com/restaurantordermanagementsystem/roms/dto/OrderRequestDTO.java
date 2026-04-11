package com.restaurantordermanagementsystem.roms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public class OrderRequestDTO {

    @NotNull(message = "User ID is required")
    private UUID userId;

    @NotNull(message = "Order items are required")
    private List<OrderItemDTO> items;

    public OrderRequestDTO() {
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public List<OrderItemDTO> getItems() {
        return items;
    }

    public void setItems(List<OrderItemDTO> items) {
        this.items = items;
    }

    public static class OrderItemDTO {
        
        @NotNull(message = "Dish ID is required")
        private UUID dishId;
        
        @Min(value = 1, message = "Quantity must be at least 1")
        private int quantity;

        public OrderItemDTO() {
        }

        public UUID getDishId() {
            return dishId;
        }

        public void setDishId(UUID dishId) {
            this.dishId = dishId;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
    }
}
