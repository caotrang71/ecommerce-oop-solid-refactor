package com.assignment01.ecommerce;

import com.assignment01.ecommerce.application.port.DiscountPolicy;
import com.assignment01.ecommerce.application.port.OrderRepository;
import com.assignment01.ecommerce.application.port.PricingService;
import com.assignment01.ecommerce.application.usecase.CreateOrderRequest;
import com.assignment01.ecommerce.application.usecase.CreateOrderResponse;
import com.assignment01.ecommerce.application.usecase.CreateOrderService;
import com.assignment01.ecommerce.domain.Customer;
import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.PaymentMethod;
import com.assignment01.ecommerce.domain.Product;
import com.assignment01.ecommerce.infrastructure.notification.CompositeNotificationService;
import com.assignment01.ecommerce.infrastructure.notification.EmailNotificationService;
import com.assignment01.ecommerce.infrastructure.notification.SmsNotificationService;
import com.assignment01.ecommerce.infrastructure.payment.CompositePaymentProcessor;
import com.assignment01.ecommerce.infrastructure.payment.CreditCardPaymentProcessor;
import com.assignment01.ecommerce.infrastructure.payment.CryptoPaymentProcessor;
import com.assignment01.ecommerce.infrastructure.payment.PaypalPaymentProcessor;
import com.assignment01.ecommerce.infrastructure.persistence.InMemoryOrderRepository;
import com.assignment01.ecommerce.infrastructure.persistence.InMemoryProductRepository;
import com.assignment01.ecommerce.infrastructure.pricing.BlackFridayDiscountPolicy;
import com.assignment01.ecommerce.infrastructure.pricing.CategoryDiscountPolicy;
import com.assignment01.ecommerce.infrastructure.pricing.SimplePricingService;
import com.assignment01.ecommerce.infrastructure.stock.SimpleStockService;
import com.assignment01.ecommerce.infrastructure.validation.SimpleOrderValidator;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        // === Product Repository Setup ===
        InMemoryProductRepository productRepository = new InMemoryProductRepository();
        Product p1 = new Product("p1", "T-Shirt", "FASHION", Money.of(20.0, "USD"), 100);
        Product p2 = new Product("p2", "Headphones", "ELECTRONICS", Money.of(50.0, "USD"), 50);
        productRepository.add(p1);
        productRepository.add(p2);

        // === Discount Policies (OCP: add new policies without modifying existing code) ===
        DiscountPolicy categoryDiscount = new CategoryDiscountPolicy("FASHION", new BigDecimal("0.10"));
        DiscountPolicy blackFridayDiscount = new BlackFridayDiscountPolicy(new BigDecimal("0.20"));

        DiscountPolicy combinedDiscount = (product, quantity) -> {
            Money d1 = categoryDiscount.calculateDiscount(product, quantity);
            Money d2 = blackFridayDiscount.calculateDiscount(product, quantity);
            return new Money(d1.getAmount().add(d2.getAmount()), d1.getCurrency());
        };

        PricingService pricingService = new SimplePricingService(combinedDiscount);
        SimpleOrderValidator orderValidator = new SimpleOrderValidator();
        SimpleStockService stockService = new SimpleStockService();

        // === Payment Processors (OCP: add new payment methods without modifying existing code) ===
        CompositePaymentProcessor paymentProcessor = new CompositePaymentProcessor();
        paymentProcessor.registerProcessor(PaymentMethod.CREDIT_CARD, new CreditCardPaymentProcessor());
        paymentProcessor.registerProcessor(PaymentMethod.PAYPAL, new PaypalPaymentProcessor());
        paymentProcessor.registerProcessor(PaymentMethod.CRYPTO, new CryptoPaymentProcessor());

        // === Notification Services (OCP: add new channels without modifying existing code) ===
        CompositeNotificationService notificationService = new CompositeNotificationService();
        notificationService.addNotificationService(new EmailNotificationService());
        notificationService.addNotificationService(new SmsNotificationService());

        OrderRepository orderRepository = new InMemoryOrderRepository();

        CreateOrderService createOrderService = new CreateOrderService(
                orderValidator,
                productRepository,
                pricingService,
                combinedDiscount,
                paymentProcessor,
                stockService,
                notificationService,
                orderRepository
        );

        Map<String, Integer> productQuantities = new HashMap<>();
        productQuantities.put("p1", 2);
        productQuantities.put("p2", 1);

        CreateOrderRequest request = new CreateOrderRequest("c1", productQuantities, PaymentMethod.CREDIT_CARD);
        Customer customer = new Customer("c1", "John Doe", "john@example.com", "123456789");

        CreateOrderResponse response = createOrderService.createOrder(request, customer);

        System.out.println("Created order " + response.getOrderId()
                + " status=" + response.getStatus()
                + " total=" + response.getTotalPrice());
    }
}

