package com.example.ricestore.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Simulated gateway for development.
 *  - Card number must be 16 digits and pass the Luhn check (try 4242 4242 4242 4242).
 *  - Cards ending in 0002 are declined, to let you test the failure path.
 * Nothing about the card is stored or logged.
 */
@Service
public class MockPaymentService implements PaymentService {

    @Override
    public PaymentResult charge(BigDecimal amount, CardDetails card) {
        String digits = card.number() == null ? "" : card.number().replaceAll("\\D", "");
        if (digits.length() != 16 || !luhn(digits)) {
            return new PaymentResult(false, null, "Invalid card number.");
        }
        if (card.cvv() == null || !card.cvv().matches("\\d{3,4}")) {
            return new PaymentResult(false, null, "Invalid CVV.");
        }
        if (card.expiry() == null || !card.expiry().matches("(0[1-9]|1[0-2])/\\d{2}")) {
            return new PaymentResult(false, null, "Expiry must be MM/YY.");
        }
        if (digits.endsWith("0002")) {
            return new PaymentResult(false, null, "Card declined by issuer.");
        }
        return new PaymentResult(true, "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase(),
                "Payment approved.");
    }

    private static boolean luhn(String digits) {
        int sum = 0;
        boolean dbl = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (dbl && (d *= 2) > 9) d -= 9;
            sum += d;
            dbl = !dbl;
        }
        return sum % 10 == 0;
    }
}
