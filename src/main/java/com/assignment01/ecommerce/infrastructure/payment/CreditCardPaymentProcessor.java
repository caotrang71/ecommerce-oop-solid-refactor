package com.assignment01.ecommerce.infrastructure.payment;

import com.assignment01.ecommerce.application.port.PaymentProcessor;
import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.PaymentMethod;

public class CreditCardPaymentProcessor implements PaymentProcessor {

    @Override
    public void processPayment(String orderId, PaymentMethod paymentMethod, Money amount) {
        if (paymentMethod != PaymentMethod.CREDIT_CARD) {
            throw new IllegalArgumentException("This processor only handles CREDIT_CARD payments");
        }
        // In a real implementation, call credit card gateway SDK here
        System.out.println("Processing CREDIT_CARD payment for order " + orderId + " amount " + amount);
    }
}
