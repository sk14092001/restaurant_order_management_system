//package com.restaurantordermanagementsystem.roms.controller;
//
//import com.restaurantordermanagementsystem.roms.dto.PaymentRequestDTO;
//import com.restaurantordermanagementsystem.roms.dto.RazorpayOrderResponseDTO;
//import com.restaurantordermanagementsystem.roms.service.PaymentService;
//import jakarta.validation.Valid;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Map;
//import java.util.UUID;
//
//@RestController
//@RequestMapping("/payments")
//public class PaymentController {
//
//    private final PaymentService paymentService;
//
//    @Autowired
//    public PaymentController(PaymentService paymentService) {
//        this.paymentService = paymentService;
//    }
//
//    @PostMapping("/create-order")
//    public ResponseEntity<RazorpayOrderResponseDTO> createRazorpayOrder(@Valid @RequestBody PaymentRequestDTO request) {
//        RazorpayOrderResponseDTO order = paymentService.createRazorpayOrder(request);
//        return new ResponseEntity<>(order, HttpStatus.CREATED);
//    }
//
//    @PostMapping("/verify")
//    public ResponseEntity<Map<String, String>> verifyPayment(@RequestBody Map<String, String> paymentDetails) {
//        boolean isValid = paymentService.verifyPaymentSignature(paymentDetails);
//
//        if (isValid) {
//            UUID orderId = UUID.fromString(paymentDetails.get("orderId"));
//            String paymentId = paymentDetails.get("razorpay_payment_id");
//            paymentService.updateOrderPaymentStatus(orderId, paymentId, "PAID");
//            return ResponseEntity.ok(Map.of("status", "success", "message", "Payment verified successfully"));
//        } else {
//            return new ResponseEntity<>(Map.of("status", "failed", "message", "Invalid payment signature"), HttpStatus.BAD_REQUEST);
//        }
//    }
//}