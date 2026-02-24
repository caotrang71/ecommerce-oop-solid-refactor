package com.assignment01.ecommerce.infrastructure.validation;

import com.assignment01.ecommerce.application.port.OrderValidator;
import com.assignment01.ecommerce.application.usecase.CreateOrderRequest;

public class SimpleOrderValidator implements OrderValidator {

    @Override
    public void validate(CreateOrderRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request must not be null");
        }
        if (request.getCustomerId() == null || request.getCustomerId().isBlank()) {
            throw new IllegalArgumentException("customerId must not be blank");
        }
        if (request.getProductQuantities() == null || request.getProductQuantities().isEmpty()) {
            throw new IllegalArgumentException("At least one product is required");
        }
        if (request.getPaymentMethod() == null) {
            throw new IllegalArgumentException("paymentMethod must not be null");
        }
    }
}

