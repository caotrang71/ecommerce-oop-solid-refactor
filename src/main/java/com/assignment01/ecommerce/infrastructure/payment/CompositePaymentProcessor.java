package com.assignment01.ecommerce.infrastructure.payment;

import com.assignment01.ecommerce.application.port.PaymentProcessor;
import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.PaymentMethod;

import java.util.HashMap;
import java.util.Map;

/**
 * A composite payment processor that delegates to specific payment processors
 * based on the payment method. This follows OCP - adding a new payment method
 * only requires creating a new processor and registering it here.
 */
public class CompositePaymentProcessor implements PaymentProcessor {

    private final Map<PaymentMethod, PaymentProcessor> processors = new HashMap<>();

    public void registerProcessor(PaymentMethod method, PaymentProcessor processor) {
        processors.put(method, processor);
    }

    @Override
    public void processPayment(String orderId, PaymentMethod paymentMethod, Money amount) {
        PaymentProcessor processor = processors.get(paymentMethod);
        if (processor == null) {
            throw new IllegalArgumentException("No processor registered for payment method: " + paymentMethod);
        }
        processor.processPayment(orderId, paymentMethod, amount);
    }
}
