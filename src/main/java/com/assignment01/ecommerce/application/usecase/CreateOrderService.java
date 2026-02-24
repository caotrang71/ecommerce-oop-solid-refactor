package com.assignment01.ecommerce.application.usecase;

import com.assignment01.ecommerce.application.port.DiscountPolicy;
import com.assignment01.ecommerce.application.port.NotificationService;
import com.assignment01.ecommerce.application.port.OrderRepository;
import com.assignment01.ecommerce.application.port.OrderValidator;
import com.assignment01.ecommerce.application.port.PaymentProcessor;
import com.assignment01.ecommerce.application.port.PricingService;
import com.assignment01.ecommerce.application.port.ProductRepository;
import com.assignment01.ecommerce.application.port.StockService;
import com.assignment01.ecommerce.domain.Customer;
import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.Order;
import com.assignment01.ecommerce.domain.OrderItem;
import com.assignment01.ecommerce.domain.OrderStatus;
import com.assignment01.ecommerce.domain.PaymentMethod;
import com.assignment01.ecommerce.domain.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CreateOrderService {

    private final OrderValidator orderValidator;
    private final ProductRepository productRepository;
    private final PricingService pricingService;
    private final DiscountPolicy discountPolicy;
    private final PaymentProcessor paymentProcessor;
    private final StockService stockService;
    private final NotificationService notificationService;
    private final OrderRepository orderRepository;

    public CreateOrderService(OrderValidator orderValidator,
                              ProductRepository productRepository,
                              PricingService pricingService,
                              DiscountPolicy discountPolicy,
                              PaymentProcessor paymentProcessor,
                              StockService stockService,
                              NotificationService notificationService,
                              OrderRepository orderRepository) {
        this.orderValidator = orderValidator;
        this.productRepository = productRepository;
        this.pricingService = pricingService;
        this.discountPolicy = discountPolicy;
        this.paymentProcessor = paymentProcessor;
        this.stockService = stockService;
        this.notificationService = notificationService;
        this.orderRepository = orderRepository;
    }

    public CreateOrderResponse createOrder(CreateOrderRequest request, Customer customer) {
        orderValidator.validate(request);

        List<OrderItem> items = new ArrayList<>();
        Money total = null;

        for (Map.Entry<String, Integer> entry : request.getProductQuantities().entrySet()) {
            String productId = entry.getKey();
            int quantity = entry.getValue();

            Product product = productRepository.findById(productId);
            stockService.ensureInStock(product, quantity);

            Money unitPrice = product.getPrice();
            Money lineDiscount = discountPolicy.calculateDiscount(product, quantity);
            Money lineTotal = pricingService.calculateLineTotal(product, quantity);

            if (total == null) {
                total = lineTotal;
            } else {
                total = total.add(lineTotal);
            }

            OrderItem orderItem = new OrderItem(product, quantity, unitPrice, lineDiscount, lineTotal);
            items.add(orderItem);
        }

        if (total == null) {
            throw new IllegalStateException("Order total must not be null");
        }

        PaymentMethod paymentMethod = request.getPaymentMethod();
        Order order = new Order(customer, items, total, paymentMethod);

        try {
            paymentProcessor.processPayment(order.getId(), paymentMethod, total);
            order.markPaid();
            for (OrderItem item : items) {
                stockService.reserve(item.getProduct(), item.getQuantity());
            }
            orderRepository.save(order);
            notificationService.notifyOrderCreated(order);
        } catch (RuntimeException ex) {
            order.markPaymentFailed();
            orderRepository.save(order);
            notificationService.notifyPaymentFailed(order, ex.getMessage());
        }

        return new CreateOrderResponse(order.getId(), total, order.getStatus(), paymentMethod);
    }
}

