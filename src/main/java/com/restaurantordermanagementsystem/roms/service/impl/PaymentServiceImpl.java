//package com.restaurantordermanagementsystem.roms.service.impl;
//
//import com.stripe.Stripe;
//import com.stripe.exception.StripeException;
//import com.stripe.model.checkout.Session;
//import com.restaurantordermanagementsystem.roms.entity.Order;
//import com.restaurantordermanagementsystem.roms.enums.PaymentStatus;
//import com.restaurantordermanagementsystem.roms.exception.ResourceNotFoundException;
//import com.restaurantordermanagementsystem.roms.repository.OrderRepository;
//import com.restaurantordermanagementsystem.roms.service.PaymentService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.Map;
//import java.util.UUID;
//
//@Service
//public class PaymentServiceImpl implements PaymentService {
//
//    private final OrderRepository orderRepository;
//
//    @Value("${stripe.secret-key}")
//    private String stripeSecretKey;
//
//    @Autowired
//    public PaymentServiceImpl(OrderRepository orderRepository) {
//        this.orderRepository = orderRepository;
//    }
//
//    @Override
//    @Transactional
//    public Map<String, String> verifyPaymentSuccess(String sessionId) {
//        Stripe.apiKey = stripeSecretKey;
//
//        try {
//            Session session = Session.retrieve(sessionId);
//
//            if ("complete".equals(session.getStatus())) {
//                String orderIdStr = session.getMetadata().get("orderId");
//                UUID orderId = UUID.fromString(orderIdStr);
//
//                Order order = orderRepository.findById(orderId)
//                        .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
//
//                // Prevent duplicate payment processing
//                if (order.getPaymentStatus() == PaymentStatus.PAID) {
//                    return Map.of(
//                        "message", "Payment already processed",
//                        "orderId", orderId.toString(),
//                        "status", order.getPaymentStatus().toString()
//                    );
//                }
//
//                // Update order with payment confirmation
//                order.setPaymentStatus(PaymentStatus.PAID);
//                order.setStripePaymentIntentId(session.getPaymentIntent());
//                orderRepository.save(order);
//
//                return Map.of(
//                    "message", "Payment successful",
//                    "orderId", orderId.toString(),
//                    "status", PaymentStatus.PAID.toString()
//                );
//            } else {
//                return Map.of(
//                    "message", "Payment not completed",
//                    "status", PaymentStatus.FAILED.toString()
//                );
//            }
//
//        } catch (StripeException e) {
//            throw new RuntimeException("Failed to verify payment: " + e.getMessage(), e);
//        }
//    }
//
//    @Override
//    @Transactional
//    public Map<String, String> checkPaymentStatus(UUID orderId) {
//        Order order = orderRepository.findById(orderId)
//                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
//
//        // If already confirmed, return status immediately
//        if (order.getPaymentStatus() == PaymentStatus.PAID) {
//            return Map.of(
//                "orderId", orderId.toString(),
//                "status", PaymentStatus.PAID.toString()
//            );
//        }
//
//        // If no session, return pending
//        if (order.getStripeSessionId() == null) {
//            return Map.of(
//                "orderId", orderId.toString(),
//                "status", order.getPaymentStatus().toString()
//            );
//        }
//
//        // Fetch latest status from Stripe
//        Stripe.apiKey = stripeSecretKey;
//        try {
//            Session session = Session.retrieve(order.getStripeSessionId());
//
//            if ("complete".equals(session.getStatus())) {
//                order.setPaymentStatus(PaymentStatus.PAID);
//                order.setStripePaymentIntentId(session.getPaymentIntent());
//                orderRepository.save(order);
//
//                return Map.of(
//                    "orderId", orderId.toString(),
//                    "status", PaymentStatus.PAID.toString()
//                );
//            }
//
//            return Map.of(
//                "orderId", orderId.toString(),
//                "status", order.getPaymentStatus().toString()
//            );
//
//        } catch (StripeException e) {
//            return Map.of(
//                "orderId", orderId.toString(),
//                "status", order.getPaymentStatus().toString(),
//                "error", "Could not retrieve latest status"
//            );
//        }
//    }
//}