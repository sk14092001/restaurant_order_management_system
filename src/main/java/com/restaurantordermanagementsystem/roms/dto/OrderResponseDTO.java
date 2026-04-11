package com.restaurantordermanagementsystem.roms.dto;

import com.restaurantordermanagementsystem.roms.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponseDTO {

    private UUID id;
    private UUID userId;
    private UUID restaurantId;
    private List<UUID> dishIds;
    private double totalPrice;
    private PaymentStatus paymentStatus;
    private LocalDateTime createdAt;
}