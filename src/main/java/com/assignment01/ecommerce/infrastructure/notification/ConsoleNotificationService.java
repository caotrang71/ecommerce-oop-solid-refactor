package com.assignment01.ecommerce.infrastructure.notification;

import com.assignment01.ecommerce.application.port.NotificationService;
import com.assignment01.ecommerce.domain.Order;

public class ConsoleNotificationService implements NotificationService {

    @Override
    public void notifyOrderCreated(Order order) {
        System.out.println("Order created: " + order.getId() + " for customer " + order.getCustomer().getId());
    }

    @Override
    public void notifyPaymentFailed(Order order, String reason) {
        System.out.println("Payment failed for order " + order.getId() + ": " + reason);
    }
}

