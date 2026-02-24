package com.assignment01.ecommerce.infrastructure.notification;

import com.assignment01.ecommerce.application.port.NotificationService;
import com.assignment01.ecommerce.domain.Order;

/**
 * Sends notifications via SMS.
 * In a real implementation, this would use an SMS provider SDK (e.g., Twilio).
 */
public class SmsNotificationService implements NotificationService {

    @Override
    public void notifyOrderCreated(Order order) {
        String phone = order.getCustomer().getPhone();
        if (phone == null || phone.isBlank()) {
            System.out.println("[SMS] No phone number for customer " + order.getCustomer().getId() + ", skipping SMS");
            return;
        }
        System.out.println("[SMS] Sending order confirmation to " + phone 
                + " for order " + order.getId());
    }

    @Override
    public void notifyPaymentFailed(Order order, String reason) {
        String phone = order.getCustomer().getPhone();
        if (phone == null || phone.isBlank()) {
            System.out.println("[SMS] No phone number for customer " + order.getCustomer().getId() + ", skipping SMS");
            return;
        }
        System.out.println("[SMS] Sending payment failure notification to " + phone 
                + " for order " + order.getId() + ": " + reason);
    }
}
