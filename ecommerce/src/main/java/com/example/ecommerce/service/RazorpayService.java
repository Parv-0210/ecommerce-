package com.example.ecommerce.service;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Razorpay Payment Service
 * 
 * This service handles all interactions with the Razorpay payment gateway.
 * It takes care of:
 * - Creating payment orders
 * - Verifying payment signatures (to ensure payments are legitimate)
 * - Capturing authorized payments
 * - Processing refunds
 * - Fetching payment details from Razorpay
 */
@Service
public class RazorpayService {

    @Autowired
    private RazorpayClient razorpayClient;

    /**
     * Create a Razorpay Payment Order
     * 
     * This creates an order on Razorpay's servers before the customer pays.
     * Think of it as reserving a payment slot with Razorpay.
     * 
     * @param amount The payment amount in paise (multiply INR by 100. e.g., ₹100 = 10,000 paise)
     * @param orderId Your internal order ID from our database
     * @param description A description of what's being paid for (shown to customer)
     * @return Order details from Razorpay including the order ID
     * @throws RazorpayException if something goes wrong with Razorpay
     */
    public JSONObject createOrder(long amount, String orderId, String description) throws RazorpayException {
        try {
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amount); // Amount in paise
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", orderId);
            orderRequest.put("description", description);

            return razorpayClient.Orders.create(orderRequest);
        } catch (RazorpayException e) {
            throw new RazorpayException("Failed to create Razorpay order: " + e.getMessage());
        }
    }

    /**
     * Verify Payment Signature (Security Check)
     * 
     * This is a crucial security step! It verifies that the payment details
     * actually came from Razorpay and haven't been tampered with.
     * 
     * Think of the signature like a digital fingerprint that only Razorpay
     * can create with the webhook secret key.
     * 
     * @param razorpayOrderId The Razorpay order ID
     * @param razorpayPaymentId The unique payment ID from Razorpay
     * @param razorpaySignature The digital signature Razorpay sent
     * @param webhookSecret Your secret key to verify the signature
     * @return true if the signature is valid (payment is authentic), false otherwise
     */
    public boolean verifyPaymentSignature(String razorpayOrderId, String razorpayPaymentId, 
                                         String razorpaySignature, String webhookSecret) {
        try {
            String payload = razorpayOrderId + "|" + razorpayPaymentId;
            String expectedSignature = generateSignature(payload, webhookSecret);
            return expectedSignature.equals(razorpaySignature);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get Payment Details from Razorpay
     * 
     * Fetches the complete information about a payment that was made.
     * This includes amount, status, card details (if applicable), etc.
     * 
     * @param paymentId The unique payment ID from Razorpay
     * @return Complete payment information
     * @throws RazorpayException if we can't reach Razorpay or the payment doesn't exist
     */
    public JSONObject fetchPaymentDetails(String paymentId) throws RazorpayException {
        try {
            return razorpayClient.Payments.fetch(paymentId);
        } catch (RazorpayException e) {
            throw new RazorpayException("Failed to fetch payment details: " + e.getMessage());
        }
    }

    /**
     * Capture an Authorized Payment
     * 
     * Some payments are first "authorized" (confirmed) and then need to be
     * "captured" (the money is actually transferred). This method captures
     * an authorized payment.
     * 
     * @param paymentId The unique payment ID from Razorpay
     * @param amount The amount to capture in paise
     * @return The captured payment details
     * @throws RazorpayException if the capture fails
     */
    public JSONObject capturePayment(String paymentId, long amount) throws RazorpayException {
        try {
            JSONObject request = new JSONObject();
            request.put("amount", amount);
            return razorpayClient.Payments.capture(paymentId, request);
        } catch (RazorpayException e) {
            throw new RazorpayException("Failed to capture payment: " + e.getMessage());
        }
    }

    /**
     * Refund a Payment
     * 
     * Returns money to the customer. You can refund the entire payment
     * or just a partial amount.
     * 
     * @param paymentId The unique payment ID from Razorpay
     * @param amount The amount to refund in paise (leave as null to refund the full amount)
     * @return Refund details including the refund ID
     * @throws RazorpayException if the refund fails
     */
    public JSONObject refundPayment(String paymentId, Long amount) throws RazorpayException {
        try {
            JSONObject request = new JSONObject();
            if (amount != null) {
                request.put("amount", amount);
            }
            return razorpayClient.Payments.refund(paymentId, request);
        } catch (RazorpayException e) {
            throw new RazorpayException("Failed to refund payment: " + e.getMessage());
        }
    }

    /**
     * Generate Payment Signature
     * 
     * Creates an HMAC SHA256 signature using the payload and secret.
     * This is used internally to verify that webhook payloads from Razorpay
     * are legitimate and haven't been modified.
     * 
     * @param payload The data to sign (typically order ID | payment ID)
     * @param secret The secret key for signing
     * @return The generated signature (a long hexadecimal string)
     */
    private String generateSignature(String payload, String secret) {
        try {
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
            javax.crypto.spec.SecretKeySpec keySpec = new javax.crypto.spec.SecretKeySpec(
                    secret.getBytes(), "HmacSHA256");
            mac.init(keySpec);
            byte[] hmacBytes = mac.doFinal(payload.getBytes());
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : hmacBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error generating signature: " + e.getMessage());
        }
    }
}
