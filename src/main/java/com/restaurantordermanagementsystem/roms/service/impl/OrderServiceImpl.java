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
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final DishRepository dishRepository;
    
    @Value("${stripe.public-key}")
    private String stripePublicKey;
    
    @Value("${stripe.secret-key}")
    private String stripeSecretKey;
    
    @Value("${stripe.success-url:http://localhost:7000/payment-success}")
    private String successUrl;
    
    @Value("${stripe.cancel-url:http://localhost:7000/payment-cancel}")
    private String cancelUrl;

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
//        User user = userRepository.findById(request.getUserId())
//                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getUserId()));

        List<UUID> dishIds = request.getItems().stream()
                .map(OrderRequestDTO.OrderItemDTO::getDishId)
                .toList();
        
        List<Dish> dishes = dishRepository.findAllByIdIn(dishIds);

        if (dishes.size() != request.getItems().size()) {
            List<UUID> foundIds = dishes.stream().map(Dish::getId).toList();
            List<UUID> missingIds = dishIds.stream()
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

        // Calculate total price with quantity
        double totalPrice = 0.0;
        for (OrderRequestDTO.OrderItemDTO item : request.getItems()) {
            Dish dish = dishes.stream()
                    .filter(d -> d.getId().equals(item.getDishId()))
                    .findFirst()
                    .get();
            totalPrice += dish.getPrice() * item.getQuantity();
        }

        // Get restaurant reference from first dish (already verified all are same restaurant)
        Restaurant restaurant = dishes.get(0).getRestaurant();

        Order order = new Order();
        order.setUser(null);
        order.setRestaurant(restaurant);
        order.setDishes(dishes);
        order.setTotalPrice(totalPrice);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);

        return mapToResponseDTO(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(UUID orderId) {
        Order order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order","id",orderId));

        return mapToResponseDTO(order);
    }

    private OrderResponseDTO mapToResponseDTO(Order order) {
        return OrderResponseDTO.builder()
                .id(order.getId())
                .userId(order.getUser() != null ? order.getUser().getId() : null)
                .restaurantId(order.getRestaurant() != null ? order.getRestaurant().getId() : null)
                .dishIds(order.getDishes()
                        .stream()
                        .map(Dish::getId)
                        .collect(Collectors.toList()))
                .totalPrice(order.getTotalPrice())
                .paymentStatus(order.getPaymentStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public void confirmOrderPayment(String orderId, String paymentIntentId) {
        Order order = orderRepository.findById(UUID.fromString(orderId))
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        // Only update if not already paid
        if (order.getPaymentStatus() != PaymentStatus.PAID) {
            order.setPaymentStatus(PaymentStatus.PAID);
            order.setStripePaymentIntentId(paymentIntentId);
            orderRepository.save(order);
            log.info("✅ Order {} marked as PAID successfully", orderId);
        } else {
            log.warn("⚠️ Order {} is already PAID, ignoring duplicate webhook", orderId);
        }
    }

    @Override
    @Transactional
    public Map<String, String> processPayment(UUID orderId) {

        // Set Stripe API Key
        Stripe.apiKey = stripeSecretKey;

        // Fetch order from database
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order", "id", orderId));

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new IllegalStateException("Order is already paid.");
        }

        try {
            // Product Data
            SessionCreateParams.LineItem.PriceData.ProductData productData =
                    SessionCreateParams.LineItem.PriceData.ProductData.builder()
                            .setName("Restaurant Order #" + order.getId())
                            .setDescription("Payment for food order")
                            .build();

            // Price Data (Amount in Paise)
            SessionCreateParams.LineItem.PriceData priceData =
                    SessionCreateParams.LineItem.PriceData.builder()
                            .setCurrency("inr")
                            .setUnitAmount((long) (order.getTotalPrice() * 100))
                            .setProductData(productData)
                            .build();

            // Line Item
            SessionCreateParams.LineItem lineItem =
                    SessionCreateParams.LineItem.builder()
                            .setQuantity(1L)
                            .setPriceData(priceData)
                            .build();

            // Checkout Session Parameters
            SessionCreateParams params =
                    SessionCreateParams.builder()
                            .setMode(SessionCreateParams.Mode.PAYMENT)
                            .setSuccessUrl(successUrl)
                            .setCancelUrl(cancelUrl)
                            .addLineItem(lineItem)
                            .putMetadata("orderId", order.getId().toString())
                            .build();

            // Create Checkout Session
            Session session = Session.create(params);

            // Save Payment Intent ID for tracking
            order.setStripePaymentIntentId(session.getPaymentIntent());
            orderRepository.save(order);

            // Return Checkout URL
            return Map.of(
                    "checkoutUrl", session.getUrl(),
                    "sessionId", session.getId(),
                    "orderId", orderId.toString(),
                    "amount", String.valueOf(order.getTotalPrice()),
                    "currency", "INR",
                    "status", "PENDING"
            );

        } catch (StripeException e) {
            throw new RuntimeException("Stripe Checkout Session creation failed: " + e.getMessage(), e);
        }
    }
}
