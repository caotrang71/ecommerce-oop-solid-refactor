package com.assignment01.ecommerce.infrastructure.notification;

import com.assignment01.ecommerce.application.port.NotificationService;
import com.assignment01.ecommerce.domain.Order;

import java.util.ArrayList;
import java.util.List;

/**
 * A composite notification service that delegates to multiple notification channels.
 * This follows OCP - adding a new notification channel only requires creating a new
 * NotificationService implementation and adding it to this composite.
 */
public class CompositeNotificationService implements NotificationService {

    private final List<NotificationService> notificationServices = new ArrayList<>();

    public void addNotificationService(NotificationService service) {
        notificationServices.add(service);
    }

    @Override
    public void notifyOrderCreated(Order order) {
        for (NotificationService service : notificationServices) {
            try {
                service.notifyOrderCreated(order);
            } catch (Exception e) {
                // Log the error but don't fail the entire notification process
                System.err.println("Failed to send notification via " + service.getClass().getSimpleName() 
                        + ": " + e.getMessage());
            }
        }
    }

    @Override
    public void notifyPaymentFailed(Order order, String reason) {
        for (NotificationService service : notificationServices) {
            try {
                service.notifyPaymentFailed(order, reason);
            } catch (Exception e) {
                // Log the error but don't fail the entire notification process
                System.err.println("Failed to send notification via " + service.getClass().getSimpleName() 
                        + ": " + e.getMessage());
            }
        }
    }
}
