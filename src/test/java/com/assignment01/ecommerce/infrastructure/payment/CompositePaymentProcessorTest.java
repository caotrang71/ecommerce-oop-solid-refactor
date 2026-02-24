package com.assignment01.ecommerce.infrastructure.payment;

import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.PaymentMethod;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CompositePaymentProcessorTest {

    @Test
    void shouldDelegateToCreditCardProcessor() {
        CompositePaymentProcessor composite = new CompositePaymentProcessor();
        TestPaymentProcessor creditCardProcessor = new TestPaymentProcessor();
        composite.registerProcessor(PaymentMethod.CREDIT_CARD, creditCardProcessor);
        
        composite.processPayment("order1", PaymentMethod.CREDIT_CARD, Money.of(100.0, "USD"));
        
        assertTrue(creditCardProcessor.wasProcessCalled());
        assertEquals("order1", creditCardProcessor.getLastOrderId());
    }

    @Test
    void shouldDelegateToCorrectProcessorBasedOnPaymentMethod() {
        CompositePaymentProcessor composite = new CompositePaymentProcessor();
        TestPaymentProcessor creditCard = new TestPaymentProcessor();
        TestPaymentProcessor paypal = new TestPaymentProcessor();
        TestPaymentProcessor crypto = new TestPaymentProcessor();
        
        composite.registerProcessor(PaymentMethod.CREDIT_CARD, creditCard);
        composite.registerProcessor(PaymentMethod.PAYPAL, paypal);
        composite.registerProcessor(PaymentMethod.CRYPTO, crypto);
        
        composite.processPayment("order1", PaymentMethod.PAYPAL, Money.of(50.0, "USD"));
        
        assertFalse(creditCard.wasProcessCalled());
        assertTrue(paypal.wasProcessCalled());
        assertFalse(crypto.wasProcessCalled());
    }

    @Test
    void shouldThrowExceptionForUnregisteredPaymentMethod() {
        CompositePaymentProcessor composite = new CompositePaymentProcessor();
        
        assertThrows(IllegalArgumentException.class, 
                () -> composite.processPayment("order1", PaymentMethod.CRYPTO, Money.of(100.0, "USD")));
    }

    // Helper test double
    private static class TestPaymentProcessor implements com.assignment01.ecommerce.application.port.PaymentProcessor {
        private boolean processCalled = false;
        private String lastOrderId;

        @Override
        public void processPayment(String orderId, PaymentMethod paymentMethod, Money amount) {
            this.processCalled = true;
            this.lastOrderId = orderId;
        }

        public boolean wasProcessCalled() {
            return processCalled;
        }

        public String getLastOrderId() {
            return lastOrderId;
        }
    }
}
