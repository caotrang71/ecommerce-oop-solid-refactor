package com.assignment01.ecommerce.application.port;

import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.PaymentMethod;

public interface PaymentProcessor {

    void processPayment(String orderId, PaymentMethod paymentMethod, Money amount);
}

