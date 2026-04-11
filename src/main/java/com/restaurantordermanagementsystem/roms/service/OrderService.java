package com.restaurantordermanagementsystem.roms.service;

import com.restaurantordermanagementsystem.roms.dto.OrderRequestDTO;
import com.restaurantordermanagementsystem.roms.dto.OrderResponseDTO;

import java.util.Map;
import java.util.UUID;

public interface OrderService {
    OrderResponseDTO createOrder(OrderRequestDTO request);
    
    OrderResponseDTO getOrderById(UUID orderId);
    
    Map<String, String> processPayment(UUID orderId);
    
    void confirmOrderPayment(String orderId, String paymentIntentId);
}
