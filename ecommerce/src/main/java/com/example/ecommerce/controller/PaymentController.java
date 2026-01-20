package com.example.ecommerce.controller;

import com.example.ecommerce.dto.PaymentRequest;
import com.example.ecommerce.dto.RazorpayOrderResponse;
import com.example.ecommerce.dto.RazorpayPaymentVerifyRequest;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    /**
     * Create Mock Payment (Testing Only)
     * 
     * Use this endpoint to test payment flow without Razorpay.
     * It auto-triggers a success webhook after 3 seconds.
     * Great for development!
     * 
     * Endpoint: POST /api/payments/create
     * 
     * @param request Order ID and amount
     * @return Payment record with PENDING status
     */
    @PostMapping("/create")
    public Payment createPayment(@Valid @RequestBody PaymentRequest request) {
        return paymentService.createPayment(request);
    }

    /**
     * Start a Real Razorpay Payment
     * 
     * Call this first to create a payment order on Razorpay.
     * It returns details needed to show the Razorpay checkout form.
     * 
     * Endpoint: POST /api/payments/razorpay/create-order
     * 
     * Example request:
     * {
     *   "orderId": "order_123",
     *   "amount": 500.00
     * }
     * 
     * @param request Your order ID and payment amount
     * @return Razorpay order details + Razorpay key ID for frontend
     */
    @PostMapping("/razorpay/create-order")
    public ResponseEntity<RazorpayOrderResponse> createRazorpayOrder(@Valid @RequestBody PaymentRequest request) {
        RazorpayOrderResponse response = paymentService.createRazorpayOrder(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Verify Completed Payment
     * 
     * After the customer successfully pays on Razorpay, your frontend
     * calls this endpoint with the payment details. We verify the payment
     * is real, update the order status to PAID, and you're done!
     * 
     * Endpoint: POST /api/payments/razorpay/verify
     * 
     * Example request:
     * {
     *   "razorpayOrderId": "order_xxx",
     *   "razorpayPaymentId": "pay_yyy",
     *   "razorpaySignature": "signature_zzz"
     * }
     * 
     * @param verifyRequest Payment details from Razorpay
     * @return Success confirmation or error message
     */
    @PostMapping("/razorpay/verify")
    public ResponseEntity<String> verifyPayment(@Valid @RequestBody RazorpayPaymentVerifyRequest verifyRequest) {
        try {
            paymentService.verifyAndProcessPayment(
                    verifyRequest.getRazorpayOrderId(),
                    verifyRequest.getRazorpayPaymentId(),
                    verifyRequest.getRazorpaySignature()
            );
            return ResponseEntity.ok("Payment verified successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Payment verification failed: " + e.getMessage());
        }
    }
}