package com.example.ecommerce.service;

import com.example.ecommerce.dto.PaymentRequest;
import com.example.ecommerce.dto.PaymentWebhookRequest;
import com.example.ecommerce.dto.RazorpayOrderResponse;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.PaymentRepository;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RazorpayService razorpayService;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.webhook.secret}")
    private String razorpayWebhookSecret;

    private RestTemplate restTemplate = new RestTemplate();

    /**
     * Initiate a Razorpay Payment
     * 
     * This is the first step in accepting payment via Razorpay. It:
     * 1. Validates that the order exists and is ready for payment
     * 2. Creates a payment order on Razorpay's servers
     * 3. Saves the payment record in our database
     * 4. Returns all details needed for the frontend to open the payment form
     * 
     * @param request Contains the order ID and amount to be paid
     * @return All the details the frontend needs to show the payment form
     */
    public RazorpayOrderResponse createRazorpayOrder(PaymentRequest request) {
        // 1. Validate Order
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!"CREATED".equals(order.getStatus())) {
            throw new RuntimeException("Order is not in CREATED state");
        }

        try {
            // 2. Create Razorpay Order
            long amountInPaise = (long) (request.getAmount() * 100);
            JSONObject razorpayOrder = razorpayService.createOrder(
                    amountInPaise,
                    request.getOrderId(),
                    "Order payment for " + request.getOrderId()
            );

            // 3. Create Payment Record
            Payment payment = new Payment();
            payment.setOrderId(request.getOrderId());
            payment.setAmount(request.getAmount());
            payment.setStatus("PENDING");
            payment.setPaymentId("razorpay_" + UUID.randomUUID().toString().substring(0, 8));
            payment.setRazorpayOrderId(razorpayOrder.getString("id"));
            payment.setCreatedAt(Instant.now());
            payment.setUpdatedAt(Instant.now());

            Payment savedPayment = paymentRepository.save(payment);

            // 4. Return Response for Frontend
            RazorpayOrderResponse response = new RazorpayOrderResponse();
            response.setRazorpayOrderId(razorpayOrder.getString("id"));
            response.setOrderId(request.getOrderId());
            response.setAmount(amountInPaise);
            response.setCurrency(razorpayOrder.getString("currency"));
            response.setKeyId(razorpayKeyId);

            return response;
        } catch (RazorpayException e) {
            throw new RuntimeException("Failed to create Razorpay order: " + e.getMessage());
        }
    }

    /**
     * Verify and Process Successful Payment
     * 
     * After the customer completes payment on Razorpay, this method:
     * 1. Verifies the payment signature (security check)
     * 2. Fetches the payment details from Razorpay
     * 3. Captures the payment if it's authorized
     * 4. Updates our database with payment status
     * 5. Updates the order status to "PAID"
     * 
     * @param razorpayOrderId The order ID from Razorpay
     * @param razorpayPaymentId The payment ID from Razorpay
     * @param razorpaySignature The security signature from Razorpay
     * @throws RuntimeException if the signature is invalid or payment verification fails
     */
    public void verifyAndProcessPayment(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) {
        // 1. Verify signature
        boolean isSignatureValid = razorpayService.verifyPaymentSignature(
                razorpayOrderId,
                razorpayPaymentId,
                razorpaySignature,
                razorpayWebhookSecret
        );

        if (!isSignatureValid) {
            throw new RuntimeException("Invalid payment signature");
        }

        try {
            // 2. Fetch payment details from Razorpay
            JSONObject paymentDetails = razorpayService.fetchPaymentDetails(razorpayPaymentId);
            String status = paymentDetails.getString("status");

            // 3. Update payment in database
            Payment payment = paymentRepository.findByRazorpayOrderId(razorpayOrderId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            payment.setRazorpayPaymentId(razorpayPaymentId);

            if ("captured".equals(status)) {
                payment.setStatus("SUCCESS");
            } else if ("authorized".equals(status)) {
                // Capture the payment
                razorpayService.capturePayment(razorpayPaymentId, (long) (payment.getAmount() * 100));
                payment.setStatus("SUCCESS");
            } else {
                payment.setStatus("FAILED");
            }

            payment.setUpdatedAt(Instant.now());
            Payment updatedPayment = paymentRepository.save(payment);

            // 4. Update order status
            updateOrderStatus(updatedPayment.getOrderId(), payment.getStatus());

        } catch (RazorpayException e) {
            throw new RuntimeException("Failed to verify payment: " + e.getMessage());
        }
    }

    /**
     * Create Mock Payment (Testing Only)
     * 
     * This method creates a fake payment for testing purposes.
     * It doesn't connect to Razorpay - instead, it automatically
     * triggers a webhook after 3 seconds to simulate a real payment.
     * 
     * Great for testing your payment flow without using real money!
     * 
     * @param request Contains the order ID and amount
     * @return The payment record with PENDING status
     */
    public Payment createPayment(PaymentRequest request) {
        // 1. Validate Order
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!"CREATED".equals(order.getStatus())) {
            throw new RuntimeException("Order is not in CREATED state");
        }

        // 2. Create Payment Record (Pending)
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setStatus("PENDING");
        payment.setCreatedAt(Instant.now());
        payment.setUpdatedAt(Instant.now());
        payment.setPaymentId("pay_mock_" + UUID.randomUUID().toString().substring(0, 8));

        Payment savedPayment = paymentRepository.save(payment);

        // 3. MOCK BANK LOGIC (Internal Self-Trigger)
        CompletableFuture.runAsync(() -> {
            try {
                TimeUnit.SECONDS.sleep(3);

                PaymentWebhookRequest webhookRequest = new PaymentWebhookRequest();
                webhookRequest.setEvent("payment.captured");

                PaymentWebhookRequest.Payload payload = new PaymentWebhookRequest.Payload();
                PaymentWebhookRequest.PaymentEntity paymentEntity = new PaymentWebhookRequest.PaymentEntity();
                PaymentWebhookRequest.Entity entity = new PaymentWebhookRequest.Entity();

                entity.setId(savedPayment.getPaymentId());
                entity.setOrderId(savedPayment.getOrderId());
                entity.setStatus("captured");

                paymentEntity.setEntity(entity);
                payload.setPayment(paymentEntity);
                webhookRequest.setPayload(payload);

                String webhookUrl = "http://localhost:8080/api/webhooks/payment";
                restTemplate.postForObject(webhookUrl, webhookRequest, String.class);

                System.out.println("✅ AUTO-TRIGGER: Webhook fired for Order " + savedPayment.getOrderId());

            } catch (Exception e) {
                System.err.println("❌ AUTO-TRIGGER FAILED: " + e.getMessage());
                e.printStackTrace();
            }
        });

        return savedPayment;
    }

    /**
     * Update payment status via webhook (legacy mock method)
     * 
     * Used by the mock payment endpoint to update payment status
     * when the auto-triggered webhook is called.
     * 
     * @param orderId Order ID
     * @param status Payment status (SUCCESS, FAILED, PENDING)
     */
    public void updatePaymentStatus(String orderId, String status) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for order"));

        payment.setStatus(status);
        payment.setUpdatedAt(Instant.now());
        paymentRepository.save(payment);

        updateOrderStatus(orderId, status);
    }

    /**
     * Update Order Status Based on Payment
     * 
     * When a payment succeeds or fails, we update the order status accordingly.
     * This keeps everything in sync across the system.
     * 
     * @param orderId Order ID
     * @param paymentStatus Payment status (SUCCESS or FAILED)
     */
     */
    private void updateOrderStatus(String orderId, String paymentStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if ("SUCCESS".equals(paymentStatus)) {
            order.setStatus("PAID");
        } else {
            order.setStatus("PAYMENT_FAILED");
        }
        orderRepository.save(order);
    }
}