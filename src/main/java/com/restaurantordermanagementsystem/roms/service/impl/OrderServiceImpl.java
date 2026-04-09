package com.restaurantordermanagementsystem.roms.service.impl;

import com.restaurantordermanagementsystem.roms.dto.OrderRequestDTO;
import com.restaurantordermanagementsystem.roms.dto.OrderResponseDTO;
import com.restaurantordermanagementsystem.roms.entity.Dish;
import com.restaurantordermanagementsystem.roms.entity.Order;
import com.restaurantordermanagementsystem.roms.entity.Restaurant;
import com.restaurantordermanagementsystem.roms.entity.User;
import com.restaurantordermanagementsystem.roms.enums.PaymentStatus;
import com.restaurantordermanagementsystem.roms.exception.BadRequestException;
import com.restaurantordermanagementsystem.roms.exception.ResourceNotFoundException;
import com.restaurantordermanagementsystem.roms.repository.DishRepository;
import com.restaurantordermanagementsystem.roms.repository.OrderRepository;
import com.restaurantordermanagementsystem.roms.repository.UserRepository;
import com.restaurantordermanagementsystem.roms.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final DishRepository dishRepository;

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository,
                            UserRepository userRepository,
                            DishRepository dishRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.dishRepository = dishRepository;
    }

    @Override
    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getUserId()));

        List<Dish> dishes = dishRepository.findAllByIdIn(request.getDishIds());

        if (dishes.size() != request.getDishIds().size()) {
            List<UUID> foundIds = dishes.stream().map(Dish::getId).toList();
            List<UUID> missingIds = request.getDishIds().stream()
                    .filter(id -> !foundIds.contains(id))
                    .toList();
            throw new ResourceNotFoundException("Dish", "id", missingIds);
        }

        UUID restaurantId = dishes.get(0).getRestaurant().getId();
        boolean allSameRestaurant = dishes.stream()
                .allMatch(dish -> dish.getRestaurant().getId().equals(restaurantId));

        if (!allSameRestaurant) {
            throw new BadRequestException("All dishes must belong to the same restaurant");
        }

        double totalPrice = dishes.stream()
                .mapToDouble(Dish::getPrice)
                .sum();

        // Get restaurant reference from first dish (already verified all are same restaurant)
        Restaurant restaurant = dishes.get(0).getRestaurant();

        Order order = new Order();
        order.setUser(user);
        order.setRestaurant(restaurant);
        order.setDishes(dishes);
        order.setTotalPrice(totalPrice);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);

        return mapToResponseDTO(savedOrder);
    }

    private OrderResponseDTO mapToResponseDTO(Order order) {
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setId(order.getId());
        
        if (order.getUser() != null) {
            dto.setUserId(order.getUser().getId());
        }
        
        if (order.getRestaurant() != null) {
            dto.setRestaurantId(order.getRestaurant().getId());
        }
        
        dto.setDishIds(order.getDishes().stream().map(Dish::getId).collect(Collectors.toList()));
        dto.setTotalPrice(order.getTotalPrice());
        dto.setPaymentStatus(order.getPaymentStatus());
        dto.setCreatedAt(order.getCreatedAt());
        return dto;
    }
}