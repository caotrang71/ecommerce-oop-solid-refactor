package com.assignment01.ecommerce.application.usecase;

import com.assignment01.ecommerce.application.port.*;
import com.assignment01.ecommerce.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CreateOrderServiceTest {

    private TestOrderValidator orderValidator;
    private TestProductRepository productRepository;
    private TestPricingService pricingService;
    private TestDiscountPolicy discountPolicy;
    private TestPaymentProcessor paymentProcessor;
    private TestStockService stockService;
    private TestNotificationService notificationService;
    private TestOrderRepository orderRepository;
    private CreateOrderService createOrderService;

    @BeforeEach
    void setUp() {
        orderValidator = new TestOrderValidator();
        productRepository = new TestProductRepository();
        pricingService = new TestPricingService();
        discountPolicy = new TestDiscountPolicy();
        paymentProcessor = new TestPaymentProcessor();
        stockService = new TestStockService();
        notificationService = new TestNotificationService();
        orderRepository = new TestOrderRepository();

        createOrderService = new CreateOrderService(
                orderValidator,
                productRepository,
                pricingService,
                discountPolicy,
                paymentProcessor,
                stockService,
                notificationService,
                orderRepository
        );

        // Add test product
        productRepository.add(new Product("p1", "T-Shirt", "FASHION", Money.of(50.0, "USD"), 100));
    }

    @Test
    void shouldCreateOrderSuccessfully() {
        Map<String, Integer> quantities = new HashMap<>();
        quantities.put("p1", 2);
        CreateOrderRequest request = new CreateOrderRequest("c1", quantities, PaymentMethod.CREDIT_CARD);
        Customer customer = new Customer("c1", "John Doe", "john@example.com", "123456789");

        CreateOrderResponse response = createOrderService.createOrder(request, customer);

        assertNotNull(response.getOrderId());
        assertEquals(OrderStatus.PAID, response.getStatus());
        assertEquals(PaymentMethod.CREDIT_CARD, response.getPaymentMethod());
        assertTrue(orderValidator.wasValidateCalled());
        assertTrue(paymentProcessor.wasProcessPaymentCalled());
        assertTrue(stockService.wasReserveCalled());
        assertTrue(notificationService.wasNotifyOrderCreatedCalled());
        assertTrue(orderRepository.wasSaveCalled());
    }

    @Test
    void shouldMarkOrderAsFailedWhenPaymentFails() {
        paymentProcessor.setShouldFail(true);
        
        Map<String, Integer> quantities = new HashMap<>();
        quantities.put("p1", 1);
        CreateOrderRequest request = new CreateOrderRequest("c1", quantities, PaymentMethod.CREDIT_CARD);
        Customer customer = new Customer("c1", "John Doe", "john@example.com", "123456789");

        CreateOrderResponse response = createOrderService.createOrder(request, customer);

        assertEquals(OrderStatus.PAYMENT_FAILED, response.getStatus());
        assertTrue(notificationService.wasNotifyPaymentFailedCalled());
        assertFalse(stockService.wasReserveCalled()); // Stock should not be reserved on payment failure
    }

    @Test
    void shouldValidateRequestBeforeProcessing() {
        orderValidator.setShouldFail(true);
        
        Map<String, Integer> quantities = new HashMap<>();
        quantities.put("p1", 1);
        CreateOrderRequest request = new CreateOrderRequest("c1", quantities, PaymentMethod.CREDIT_CARD);
        Customer customer = new Customer("c1", "John Doe", "john@example.com", "123456789");

        assertThrows(RuntimeException.class, () -> createOrderService.createOrder(request, customer));
    }

    // Test doubles

    private static class TestOrderValidator implements OrderValidator {
        private boolean validateCalled = false;
        private boolean shouldFail = false;

        @Override
        public void validate(CreateOrderRequest request) {
            validateCalled = true;
            if (shouldFail) {
                throw new RuntimeException("Validation failed");
            }
        }

        public boolean wasValidateCalled() { return validateCalled; }
        public void setShouldFail(boolean shouldFail) { this.shouldFail = shouldFail; }
    }

    private static class TestProductRepository implements ProductRepository {
        private final Map<String, Product> products = new HashMap<>();

        @Override
        public Product findById(String productId) {
            return products.get(productId);
        }

        public void add(Product product) {
            products.put(product.getId(), product);
        }
    }

    private static class TestPricingService implements PricingService {
        @Override
        public Money calculateLineTotal(Product product, int quantity) {
            return product.getPrice().multiply(quantity);
        }
    }

    private static class TestDiscountPolicy implements DiscountPolicy {
        @Override
        public Money calculateDiscount(Product product, int quantity) {
            return Money.of(0, product.getPrice().getCurrency());
        }
    }

    private static class TestPaymentProcessor implements PaymentProcessor {
        private boolean processPaymentCalled = false;
        private boolean shouldFail = false;

        @Override
        public void processPayment(String orderId, PaymentMethod paymentMethod, Money amount) {
            processPaymentCalled = true;
            if (shouldFail) {
                throw new RuntimeException("Payment failed");
            }
        }

        public boolean wasProcessPaymentCalled() { return processPaymentCalled; }
        public void setShouldFail(boolean shouldFail) { this.shouldFail = shouldFail; }
    }

    private static class TestStockService implements StockService {
        private boolean ensureInStockCalled = false;
        private boolean reserveCalled = false;

        @Override
        public void ensureInStock(Product product, int quantity) {
            ensureInStockCalled = true;
        }

        @Override
        public void reserve(Product product, int quantity) {
            reserveCalled = true;
        }

        public boolean wasEnsureInStockCalled() { return ensureInStockCalled; }
        public boolean wasReserveCalled() { return reserveCalled; }
    }

    private static class TestNotificationService implements NotificationService {
        private boolean notifyOrderCreatedCalled = false;
        private boolean notifyPaymentFailedCalled = false;

        @Override
        public void notifyOrderCreated(Order order) {
            notifyOrderCreatedCalled = true;
        }

        @Override
        public void notifyPaymentFailed(Order order, String reason) {
            notifyPaymentFailedCalled = true;
        }

        public boolean wasNotifyOrderCreatedCalled() { return notifyOrderCreatedCalled; }
        public boolean wasNotifyPaymentFailedCalled() { return notifyPaymentFailedCalled; }
    }

    private static class TestOrderRepository implements OrderRepository {
        private boolean saveCalled = false;

        @Override
        public void save(Order order) {
            saveCalled = true;
        }

        @Override
        public Order findById(String orderId) {
            return null;
        }

        public boolean wasSaveCalled() { return saveCalled; }
    }
}
