package com.assignment01.ecommerce.application.usecase;

import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.OrderStatus;
import com.assignment01.ecommerce.domain.PaymentMethod;

public class CreateOrderResponse {

    private final String orderId;
    private final Money totalPrice;
    private final OrderStatus status;
    private final PaymentMethod paymentMethod;

    public CreateOrderResponse(String orderId, Money totalPrice, OrderStatus status, PaymentMethod paymentMethod) {
        this.orderId = orderId;
        this.totalPrice = totalPrice;
        this.status = status;
        this.paymentMethod = paymentMethod;
    }

    public String getOrderId() {
        return orderId;
    }

    public Money getTotalPrice() {
        return totalPrice;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }
}

