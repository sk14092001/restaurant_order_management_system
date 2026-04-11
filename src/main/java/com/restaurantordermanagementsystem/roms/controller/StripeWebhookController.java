package com.restaurantordermanagementsystem.roms.controller;

import com.google.gson.JsonObject;
import com.restaurantordermanagementsystem.roms.service.OrderService;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/stripe/webhook")
@RequiredArgsConstructor
@Slf4j
public class StripeWebhookController {

    private final OrderService orderService;

    @Value("${stripe.webhook.secret}")
    private String webhookSecret;

    @Value("${stripe.secret.key}")
    private String stripeSecretKey;

    /**
     * Initialize Stripe API key once during application startup.
     */
    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeSecretKey;
        log.info("✅ Stripe API key initialized successfully.");
    }

    /**
     * Stripe Webhook Endpoint
     */
    @PostMapping
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {

        Event event;

        try {
            // Verify webhook signature
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
        } catch (SignatureVerificationException e) {
            log.error("❌ Invalid Stripe webhook signature.", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid signature");
        } catch (Exception e) {
            log.error("❌ Error verifying Stripe webhook.", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Webhook error");
        }

        log.info("📩 Received Stripe event: {}", event.getType());

        // Handle Stripe events
        switch (event.getType()) {
            case "checkout.session.completed":
                handleCheckoutSessionCompleted(event);
                break;

            case "payment_intent.payment_failed":
                log.warn("❌ Payment failed.");
                break;

            case "checkout.session.expired":
                log.warn("⚠️ Checkout session expired.");
                break;

            case "payment_intent.succeeded":
            case "payment_intent.created":
            case "charge.succeeded":
            case "charge.updated":
                log.info("ℹ️ Ignored event: {}", event.getType());
                break;

            default:
                log.info("ℹ️ Unhandled event type: {}", event.getType());
        }

        return ResponseEntity.ok("Webhook processed successfully");
    }


    private void handleCheckoutSessionCompleted(Event event) {
        try {
            Session session = null;

            // Attempt to deserialize the session
            var deserializer = event.getDataObjectDeserializer();
            Optional<StripeObject> stripeObject = deserializer.getObject();

            if (stripeObject.isPresent() && stripeObject.get() instanceof Session) {
                session = (Session) stripeObject.get();
            } else {
                log.warn("⚠️ Deserialization failed. Attempting fallback retrieval...");

                // Extract session ID directly from the event
                String sessionId = ((Session) event.getData().getObject()).getId();
                log.info("🔎 Retrieved Session ID from event: {}", sessionId);

                // Retrieve session from Stripe
                session = Session.retrieve(sessionId);
            }

            if (session == null) {
                log.error("❌ Unable to retrieve Stripe session.");
                return;
            }

            // Extract metadata
            String orderId = session.getMetadata() != null
                    ? session.getMetadata().get("orderId")
                    : null;

            String paymentIntentId = session.getPaymentIntent();

            log.info("🧾 Stripe Session ID: {}", session.getId());
            log.info("💳 Payment Intent ID: {}", paymentIntentId);
            log.info("✅ Payment successful for Order ID: {}", orderId);

            // Update order status
            if (orderId != null && !orderId.isBlank()) {
                orderService.confirmOrderPayment(orderId, paymentIntentId);
            } else {
                log.error("❌ Order ID not found in session metadata.");
            }

        } catch (Exception e) {
            log.error("❌ Error processing checkout.session.completed", e);
        }
    }
}