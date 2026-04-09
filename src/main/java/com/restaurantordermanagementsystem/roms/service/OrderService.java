package com.restaurantordermanagementsystem.roms.service;

import com.restaurantordermanagementsystem.roms.dto.OrderRequestDTO;
import com.restaurantordermanagementsystem.roms.dto.OrderResponseDTO;

public interface OrderService {
    OrderResponseDTO createOrder(OrderRequestDTO request);
}