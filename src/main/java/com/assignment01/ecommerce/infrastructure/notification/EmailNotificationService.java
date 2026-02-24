package com.assignment01.ecommerce.infrastructure.notification;

import com.assignment01.ecommerce.application.port.NotificationService;
import com.assignment01.ecommerce.domain.Order;

/**
 * Sends notifications via Email.
 * In a real implementation, this would use an email provider SDK (e.g., SendGrid, AWS SES).
 */
public class EmailNotificationService implements NotificationService {

    @Override
    public void notifyOrderCreated(Order order) {
        String email = order.getCustomer().getEmail();
        System.out.println("[EMAIL] Sending order confirmation to " + email 
                + " for order " + order.getId());
    }

    @Override
    public void notifyPaymentFailed(Order order, String reason) {
        String email = order.getCustomer().getEmail();
        System.out.println("[EMAIL] Sending payment failure notification to " + email 
                + " for order " + order.getId() + ": " + reason);
    }
}
