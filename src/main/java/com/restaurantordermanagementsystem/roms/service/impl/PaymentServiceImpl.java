//package com.restaurantordermanagementsystem.roms.service.impl;
//
//import com.razorpay.RazorpayClient;
//import com.razorpay.RazorpayException;
//import com.restaurantordermanagementsystem.roms.dto.PaymentRequestDTO;
//import com.restaurantordermanagementsystem.roms.dto.RazorpayOrderResponseDTO;
//import com.restaurantordermanagementsystem.roms.entity.Order;
//import com.restaurantordermanagementsystem.roms.enums.PaymentStatus;
//import com.restaurantordermanagementsystem.roms.exception.ResourceNotFoundException;
//import com.restaurantordermanagementsystem.roms.repository.OrderRepository;
//import com.restaurantordermanagementsystem.roms.service.PaymentService;
//import org.json.JSONObject;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import javax.crypto.Mac;
//import javax.crypto.spec.SecretKeySpec;
//import java.util.Map;
//import java.util.UUID;
//
//@Service
//public class PaymentServiceImpl implements PaymentService {
//
//    private final RazorpayClient razorpayClient;
//    private final OrderRepository orderRepository;
//
//    @Value("${razorpay.key-id}")
//    private String razorpayKeyId;
//
//    @Value("${razorpay.key-secret}")
//    private String razorpayKeySecret;
//
//    @Value("${razorpay.currency}")
//    private String currency;
//
//    private static final String HMAC_SHA256 = "HmacSHA256";
//
//    @Autowired
//    public PaymentServiceImpl(RazorpayClient razorpayClient, OrderRepository orderRepository) {
//        this.razorpayClient = razorpayClient;
//        this.orderRepository = orderRepository;
//    }
//
//    @Override
//    public RazorpayOrderResponseDTO createRazorpayOrder(PaymentRequestDTO request) {
//        Order order = orderRepository.findById(request.getOrderId())
//                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", request.getOrderId()));
//
//        try {
//            JSONObject orderRequest = new JSONObject();
//            orderRequest.put("amount", convertToPaise(order.getTotalPrice()));
//            orderRequest.put("currency", currency);
//            orderRequest.put("receipt", request.getOrderId().toString());
//
//            com.razorpay.Order razorpayOrder = razorpayClient.orders.create(orderRequest);
//
//            return new RazorpayOrderResponseDTO(
//                    razorpayOrder.get("id"),
//                    order.getTotalPrice(),
//                    currency,
//                    razorpayKeyId
//            );
//
//        } catch (RazorpayException e) {
//            throw new RuntimeException("Failed to create Razorpay order: " + e.getMessage(), e);
//        }
//    }
//
//    @Override
//    public boolean verifyPaymentSignature(Map<String, String> paymentDetails) {
//        try {
//            String razorpayOrderId = paymentDetails.get("razorpay_order_id");
//            String razorpayPaymentId = paymentDetails.get("razorpay_payment_id");
//            String razorpaySignature = paymentDetails.get("razorpay_signature");
//
//            // ✅ Correct Razorpay signature format: razorpay_order_id + "|" + razorpay_payment_id
//            // ❌ Do NOT use your internal database order UUID here
//            String payload = razorpayOrderId + "|" + razorpayPaymentId;
//
//            Mac sha256_HMAC = Mac.getInstance(HMAC_SHA256);
//            SecretKeySpec secret_key = new SecretKeySpec(razorpayKeySecret.getBytes(), HMAC_SHA256);
//            sha256_HMAC.init(secret_key);
//
//            byte[] hash = sha256_HMAC.doFinal(payload.getBytes());
//            String generatedSignature = bytesToHex(hash);
//
//            return generatedSignature.equals(razorpaySignature);
//
//        } catch (Exception e) {
//            throw new RuntimeException("Payment signature verification failed: " + e.getMessage(), e);
//        }
//    }
//
//    @Override
//    @Transactional
//    public void updateOrderPaymentStatus(UUID orderId, String razorpayPaymentId, String status) {
//        Order order = orderRepository.findById(orderId)
//                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
//
//        order.setPaymentStatus(PaymentStatus.valueOf(status));
//        order.setRazorpayPaymentId(razorpayPaymentId);
//        orderRepository.save(order);
//    }
//
//    private int convertToPaise(double amount) {
//        return (int) (amount * 100);
//    }
//
//    private String bytesToHex(byte[] bytes) {
//        StringBuilder sb = new StringBuilder();
//        for (byte b : bytes) {
//            sb.append(String.format("%02x", b));
//        }
//        return sb.toString();
//    }
//}