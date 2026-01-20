package com.example.ecommerce.config;

import com.razorpay.RazorpayClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Razorpay Configuration
 * 
 * This class sets up the Razorpay payment gateway client with your API credentials.
 * It reads the credentials from application.yaml and creates a Razorpay client bean
 * that can be injected into services throughout the application.
 */
@Configuration
public class RazorpayConfig {

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    /**
     * Initialize Razorpay Client
     * 
     * Creates and provides a Razorpay client bean that's ready to communicate
     * with Razorpay's payment API. This bean is automatically injected into
     * services that need it.
     * 
     * @return A configured RazorpayClient instance
     * @throws Exception if the Razorpay credentials are invalid
     */
    @Bean
    public RazorpayClient razorpayClient() throws Exception {
        return new RazorpayClient(razorpayKeyId, razorpayKeySecret);
    }
}
