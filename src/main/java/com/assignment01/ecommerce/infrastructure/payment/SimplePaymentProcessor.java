package com.assignment01.ecommerce.infrastructure.payment;

import com.assignment01.ecommerce.application.port.PaymentProcessor;
import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.PaymentMethod;

public class SimplePaymentProcessor implements PaymentProcessor {

    @Override
    public void processPayment(String orderId, PaymentMethod paymentMethod, Money amount) {
        switch (paymentMethod) {
            case CREDIT_CARD:
                processCreditCard(orderId, amount);
                break;
            case PAYPAL:
                processPaypal(orderId, amount);
                break;
            case CRYPTO:
                processCrypto(orderId, amount);
                break;
            default:
                throw new IllegalArgumentException("Unsupported payment method: " + paymentMethod);
        }
    }

    private void processCreditCard(String orderId, Money amount) {
        // In a real implementation, call credit card gateway SDK here
        System.out.println("Processing CREDIT_CARD payment for order " + orderId + " amount " + amount);
    }

    private void processPaypal(String orderId, Money amount) {
        // In a real implementation, call PayPal API here
        System.out.println("Processing PAYPAL payment for order " + orderId + " amount " + amount);
    }

    private void processCrypto(String orderId, Money amount) {
        // In a real implementation, call Crypto payment provider here
        System.out.println("Processing CRYPTO payment for order " + orderId + " amount " + amount);
    }
}

