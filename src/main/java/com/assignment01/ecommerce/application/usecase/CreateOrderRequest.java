package com.assignment01.ecommerce.application.usecase;

import com.assignment01.ecommerce.domain.PaymentMethod;

import java.util.Map;

public class CreateOrderRequest {

    private final String customerId;
    private final Map<String, Integer> productQuantities;
    private final PaymentMethod paymentMethod;

    public CreateOrderRequest(String customerId, Map<String, Integer> productQuantities, PaymentMethod paymentMethod) {
        this.customerId = customerId;
        this.productQuantities = Map.copyOf(productQuantities);
        this.paymentMethod = paymentMethod;
    }

    public String getCustomerId() {
        return customerId;
    }

    public Map<String, Integer> getProductQuantities() {
        return productQuantities;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }
}

