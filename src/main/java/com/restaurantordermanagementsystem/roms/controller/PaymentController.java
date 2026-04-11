//package com.restaurantordermanagementsystem.roms.controller;
//
//import com.restaurantordermanagementsystem.roms.service.PaymentService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Map;
//import java.util.UUID;
//
//@RestController
//@RequestMapping("/payment")
//public class PaymentController {
//
//    private final PaymentService paymentService;
//
//    @Autowired
//    public PaymentController(PaymentService paymentService) {
//        this.paymentService = paymentService;
//    }
//
//    @GetMapping("/success")
//    public ResponseEntity<Map<String, String>> paymentSuccess(@RequestParam("session_id") String sessionId) {
//        Map<String, String> result = paymentService.verifyPaymentSuccess(sessionId);
//        return ResponseEntity.ok(result);
//    }
//
//    @GetMapping("/{id}/payment-status")
//    public ResponseEntity<Map<String, String>> getPaymentStatus(@PathVariable UUID id) {
//        Map<String, String> status = paymentService.checkPaymentStatus(id);
//        return ResponseEntity.ok(status);
//    }
//}