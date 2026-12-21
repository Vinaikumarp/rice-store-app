package com.example.ricestore.service;

import java.math.BigDecimal;

/**
 * Payment abstraction. Replace {@link MockPaymentService} with a Razorpay/Stripe implementation
 * (using their hosted checkout / tokens) for real payments. Never store raw card data.
 */
public interface PaymentService {

    record CardDetails(String holderName, String number, String expiry, String cvv) {}

    record PaymentResult(boolean success, String transactionId, String message) {}

    PaymentResult charge(BigDecimal amount, CardDetails card);
}
