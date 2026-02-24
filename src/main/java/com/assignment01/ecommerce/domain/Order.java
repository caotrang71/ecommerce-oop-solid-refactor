package com.assignment01.ecommerce.domain;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Order {

    private final String id;
    private final Customer customer;
    private final List<OrderItem> items;
    private final Money totalPrice;
    private final PaymentMethod paymentMethod;
    private OrderStatus status;

    public Order(Customer customer, List<OrderItem> items, Money totalPrice, PaymentMethod paymentMethod) {
        if (customer == null) {
            throw new IllegalArgumentException("customer must not be null");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("items must not be empty");
        }
        if (totalPrice == null) {
            throw new IllegalArgumentException("totalPrice must not be null");
        }
        if (paymentMethod == null) {
            throw new IllegalArgumentException("paymentMethod must not be null");
        }
        this.id = UUID.randomUUID().toString();
        this.customer = customer;
        this.items = List.copyOf(items);
        this.totalPrice = totalPrice;
        this.paymentMethod = paymentMethod;
        this.status = OrderStatus.PENDING_PAYMENT;
    }

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public Money getTotalPrice() {
        return totalPrice;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void markPaid() {
        this.status = OrderStatus.PAID;
    }

    public void markPaymentFailed() {
        this.status = OrderStatus.PAYMENT_FAILED;
    }

    public void cancel() {
        this.status = OrderStatus.CANCELLED;
    }
}

