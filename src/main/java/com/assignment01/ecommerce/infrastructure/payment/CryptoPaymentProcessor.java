package com.assignment01.ecommerce.infrastructure.payment;

import com.assignment01.ecommerce.application.port.PaymentProcessor;
import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.PaymentMethod;

public class CryptoPaymentProcessor implements PaymentProcessor {

    @Override
    public void processPayment(String orderId, PaymentMethod paymentMethod, Money amount) {
        if (paymentMethod != PaymentMethod.CRYPTO) {
            throw new IllegalArgumentException("This processor only handles CRYPTO payments");
        }
        // In a real implementation, call Crypto payment provider here
        System.out.println("Processing CRYPTO payment for order " + orderId + " amount " + amount);
    }
}
