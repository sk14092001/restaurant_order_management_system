package com.restaurantordermanagementsystem.roms.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public class OrderRequestDTO {

    @NotNull(message = "User ID is required")
    private UUID userId;

    @NotNull(message = "Dish IDs are required")
    private List<UUID> dishIds;

    public OrderRequestDTO() {
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public List<UUID> getDishIds() {
        return dishIds;
    }

    public void setDishIds(List<UUID> dishIds) {
        this.dishIds = dishIds;
    }
}