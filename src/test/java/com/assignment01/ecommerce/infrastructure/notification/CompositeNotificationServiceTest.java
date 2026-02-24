package com.assignment01.ecommerce.infrastructure.notification;

import com.assignment01.ecommerce.application.port.NotificationService;
import com.assignment01.ecommerce.domain.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CompositeNotificationServiceTest {

    private Order createTestOrder() {
        Customer customer = new Customer("c1", "John Doe", "john@example.com", "123456789");
        Product product = new Product("p1", "T-Shirt", "FASHION", Money.of(50.0, "USD"), 100);
        OrderItem item = new OrderItem(product, 2, product.getPrice(), Money.of(5.0, "USD"), Money.of(95.0, "USD"));
        return new Order(customer, List.of(item), Money.of(95.0, "USD"), PaymentMethod.CREDIT_CARD);
    }

    @Test
    void shouldNotifyAllRegisteredServices() {
        CompositeNotificationService composite = new CompositeNotificationService();
        TestNotificationService service1 = new TestNotificationService();
        TestNotificationService service2 = new TestNotificationService();
        
        composite.addNotificationService(service1);
        composite.addNotificationService(service2);
        
        Order order = createTestOrder();
        composite.notifyOrderCreated(order);
        
        assertTrue(service1.wasOrderCreatedCalled());
        assertTrue(service2.wasOrderCreatedCalled());
    }

    @Test
    void shouldNotifyPaymentFailedToAllServices() {
        CompositeNotificationService composite = new CompositeNotificationService();
        TestNotificationService service1 = new TestNotificationService();
        TestNotificationService service2 = new TestNotificationService();
        
        composite.addNotificationService(service1);
        composite.addNotificationService(service2);
        
        Order order = createTestOrder();
        composite.notifyPaymentFailed(order, "Insufficient funds");
        
        assertTrue(service1.wasPaymentFailedCalled());
        assertTrue(service2.wasPaymentFailedCalled());
        assertEquals("Insufficient funds", service1.getLastFailureReason());
    }

    @Test
    void shouldContinueNotifyingOtherServicesWhenOneFails() {
        CompositeNotificationService composite = new CompositeNotificationService();
        FailingNotificationService failingService = new FailingNotificationService();
        TestNotificationService successService = new TestNotificationService();
        
        composite.addNotificationService(failingService);
        composite.addNotificationService(successService);
        
        Order order = createTestOrder();
        // Should not throw, should continue to next service
        assertDoesNotThrow(() -> composite.notifyOrderCreated(order));
        assertTrue(successService.wasOrderCreatedCalled());
    }

    // Test doubles
    private static class TestNotificationService implements NotificationService {
        private boolean orderCreatedCalled = false;
        private boolean paymentFailedCalled = false;
        private String lastFailureReason;

        @Override
        public void notifyOrderCreated(Order order) {
            orderCreatedCalled = true;
        }

        @Override
        public void notifyPaymentFailed(Order order, String reason) {
            paymentFailedCalled = true;
            lastFailureReason = reason;
        }

        public boolean wasOrderCreatedCalled() { return orderCreatedCalled; }
        public boolean wasPaymentFailedCalled() { return paymentFailedCalled; }
        public String getLastFailureReason() { return lastFailureReason; }
    }

    private static class FailingNotificationService implements NotificationService {
        @Override
        public void notifyOrderCreated(Order order) {
            throw new RuntimeException("Simulated failure");
        }

        @Override
        public void notifyPaymentFailed(Order order, String reason) {
            throw new RuntimeException("Simulated failure");
        }
    }
}
