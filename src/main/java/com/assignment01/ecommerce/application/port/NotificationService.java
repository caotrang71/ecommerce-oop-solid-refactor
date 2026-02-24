package com.assignment01.ecommerce.application.port;

import com.assignment01.ecommerce.domain.Order;

public interface NotificationService {

    void notifyOrderCreated(Order order);

    void notifyPaymentFailed(Order order, String reason);
}

