package com.restaurantordermanagementsystem.roms.controller;

import com.restaurantordermanagementsystem.roms.dto.OrderRequestDTO;
import com.restaurantordermanagementsystem.roms.dto.OrderResponseDTO;
import com.restaurantordermanagementsystem.roms.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponseDTO> createOrder(@Valid @RequestBody OrderRequestDTO request) {
        OrderResponseDTO createdOrder = orderService.createOrder(request);
        return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
    }

    @PostMapping("/{id}/checkout")
    public ResponseEntity<Map<String, String>> createStripeCheckoutSession(@PathVariable UUID id) {
        Map<String, String> checkoutSession = orderService.processPayment(id);
        return ResponseEntity.ok(checkoutSession);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable UUID id) {
        OrderResponseDTO order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }
}
