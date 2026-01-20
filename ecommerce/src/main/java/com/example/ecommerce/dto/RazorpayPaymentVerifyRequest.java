package com.example.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for verifying Razorpay payment
 * Contains payment details returned by Razorpay after payment
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RazorpayPaymentVerifyRequest {
    @NotBlank(message = "Razorpay Order ID is required")
    private String razorpayOrderId;
    
    @NotBlank(message = "Razorpay Payment ID is required")
    private String razorpayPaymentId;
    
    @NotBlank(message = "Razorpay Signature is required")
    private String razorpaySignature;

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public void setRazorpayOrderId(String razorpayOrderId) {
        this.razorpayOrderId = razorpayOrderId;
    }

    public String getRazorpayPaymentId() {
        return razorpayPaymentId;
    }

    public void setRazorpayPaymentId(String razorpayPaymentId) {
        this.razorpayPaymentId = razorpayPaymentId;
    }

    public String getRazorpaySignature() {
        return razorpaySignature;
    }

    public void setRazorpaySignature(String razorpaySignature) {
        this.razorpaySignature = razorpaySignature;
    }
}
