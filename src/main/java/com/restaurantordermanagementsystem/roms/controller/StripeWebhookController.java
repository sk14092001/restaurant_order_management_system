//package com.restaurantordermanagementsystem.roms.controller;
//
//import com.stripe.exception.SignatureVerificationException;
//import com.stripe.model.Event;
//import com.stripe.model.checkout.Session;
//import com.stripe.net.Webhook;
//import com.restaurantordermanagementsystem.roms.service.OrderService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Map;
//
//@RestController
//@RequestMapping("/webhooks/stripe")
//public class StripeWebhookController {
//
//    private final OrderService orderService;
//
//    @Value("${stripe.webhook-secret}")
//    private String webhookSecret;
//
//    @Autowired
//    public StripeWebhookController(OrderService orderService) {
//        this.orderService = orderService;
//    }
//
//    @PostMapping
//    public ResponseEntity<Void> handleStripeWebhook(
//            @RequestBody String payload,
//            @RequestHeader("Stripe-Signature") String sigHeader) {
//
//        try {
//            Event event = Webhook.constructEvent(
//                    payload, sigHeader, webhookSecret
//            );
//
//            if ("checkout.session.completed".equals(event.getType())) {
//                Session session = (Session) event.getDataObjectDeserializer().getObject().get();
//                String orderId = session.getMetadata().get("orderId");
//                String paymentIntentId = session.getPaymentIntent();
//
//                orderService.confirmOrderPayment(orderId, paymentIntentId);
//            }
//
//            return ResponseEntity.ok().build();
//
//        } catch (SignatureVerificationException e) {
//            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
//        } catch (Exception e) {
//            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
//        }
//    }
//}