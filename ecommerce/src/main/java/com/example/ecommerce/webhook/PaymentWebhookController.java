package com.example.ecommerce.webhook;

import com.example.ecommerce.dto.PaymentWebhookRequest;
import com.example.ecommerce.service.PaymentService;
import com.example.ecommerce.service.RazorpayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
public class PaymentWebhookController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private RazorpayService razorpayService;

    @Value("${razorpay.webhook.secret}")
    private String razorpayWebhookSecret;

    /**
     * Handle mock payment webhook (for testing without Razorpay)
     * @param request PaymentWebhookRequest
     */
    @PostMapping("/payment")
    public void handlePaymentWebhook(@RequestBody PaymentWebhookRequest request) {
        // Extract necessary data from the Mock/Razorpay JSON structure
        String orderId = request.getPayload()
                .getPayment()
                .getEntity()
                .getOrderId();

        String status = request.getPayload()
                .getPayment()
                .getEntity()
                .getStatus();

        String internalStatus = "captured".equalsIgnoreCase(status) || "SUCCESS".equalsIgnoreCase(status)
                ? "SUCCESS"
                : "FAILED";

        paymentService.updatePaymentStatus(orderId, internalStatus);
    }

    /**
     * Handle Razorpay webhook events
     * @param payload Razorpay webhook payload
     * @param signature Razorpay signature for verification
     */
    @PostMapping("/razorpay")
    public void handleRazorpayWebhook(
            @RequestBody String payload,
            @RequestHeader(value = "X-Razorpay-Signature") String signature) {
        try {
            // Verify webhook signature
            boolean isSignatureValid = verifyWebhookSignature(payload, signature);
            
            if (!isSignatureValid) {
                throw new RuntimeException("Invalid webhook signature");
            }

            // Parse webhook payload
            com.google.gson.JsonParser parser = new com.google.gson.JsonParser();
            com.google.gson.JsonObject jsonPayload = parser.parse(payload).getAsJsonObject();
            String event = jsonPayload.get("event").getAsString();

            if ("payment.authorized".equals(event) || "payment.captured".equals(event)) {
                // Extract payment details
                String paymentId = jsonPayload.getAsJsonObject("payload")
                        .getAsJsonObject("payment")
                        .getAsJsonObject("entity")
                        .get("id").getAsString();

                String orderId = jsonPayload.getAsJsonObject("payload")
                        .getAsJsonObject("payment")
                        .getAsJsonObject("entity")
                        .get("receipt").getAsString();

                String status = jsonPayload.getAsJsonObject("payload")
                        .getAsJsonObject("payment")
                        .getAsJsonObject("entity")
                        .get("status").getAsString();

                // Update payment status
                String internalStatus = "captured".equals(status) || "authorized".equals(status) 
                        ? "SUCCESS" 
                        : "FAILED";
                
                paymentService.updatePaymentStatus(orderId, internalStatus);
            }
        } catch (Exception e) {
            System.err.println("Error processing Razorpay webhook: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Verify Razorpay webhook signature
     * @param payload Webhook payload
     * @param signature Razorpay signature
     * @return true if signature is valid
     */
    private boolean verifyWebhookSignature(String payload, String signature) {
        try {
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
            javax.crypto.spec.SecretKeySpec keySpec = new javax.crypto.spec.SecretKeySpec(
                    razorpayWebhookSecret.getBytes(), "HmacSHA256");
            mac.init(keySpec);
            byte[] hmacBytes = mac.doFinal(payload.getBytes());
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : hmacBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            
            return hexString.toString().equals(signature);
        } catch (Exception e) {
            return false;
        }
    }
}