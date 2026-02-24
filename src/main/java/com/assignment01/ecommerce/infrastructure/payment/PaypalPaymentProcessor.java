package com.assignment01.ecommerce.infrastructure.payment;

import com.assignment01.ecommerce.application.port.PaymentProcessor;
import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.PaymentMethod;

public class PaypalPaymentProcessor implements PaymentProcessor {

    @Override
    public void processPayment(String orderId, PaymentMethod paymentMethod, Money amount) {
        if (paymentMethod != PaymentMethod.PAYPAL) {
            throw new IllegalArgumentException("This processor only handles PAYPAL payments");
        }
        // In a real implementation, call PayPal API here
        System.out.println("Processing PAYPAL payment for order " + orderId + " amount " + amount);
    }
}
