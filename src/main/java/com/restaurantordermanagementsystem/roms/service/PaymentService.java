//package com.restaurantordermanagementsystem.roms.service;
//
//import com.restaurantordermanagementsystem.roms.dto.PaymentRequestDTO;
//import com.restaurantordermanagementsystem.roms.dto.RazorpayOrderResponseDTO;
//import org.json.JSONObject;
//
//import java.util.Map;
//import java.util.UUID;
//
//public interface PaymentService {
//    RazorpayOrderResponseDTO createRazorpayOrder(PaymentRequestDTO request);
//
//    boolean verifyPaymentSignature(Map<String, String> paymentDetails);
//
//    void updateOrderPaymentStatus(UUID orderId, String razorpayPaymentId, String status);
//}