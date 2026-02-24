package com.assignment01.ecommerce.application.port;

import com.assignment01.ecommerce.application.usecase.CreateOrderRequest;

public interface OrderValidator {

    void validate(CreateOrderRequest request);
}

