package com.assignment01.ecommerce.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    private Customer createCustomer() {
        return new Customer("c1", "John Doe", "john@example.com", "123456789");
    }

    private Product createProduct() {
        return new Product("p1", "T-Shirt", "FASHION", Money.of(50.0, "USD"), 100);
    }

    private OrderItem createOrderItem() {
        Product product = createProduct();
        return new OrderItem(product, 2, product.getPrice(), Money.of(5.0, "USD"), Money.of(95.0, "USD"));
    }

    @Test
    void shouldCreateOrderWithValidValues() {
        Customer customer = createCustomer();
        List<OrderItem> items = List.of(createOrderItem());
        Money total = Money.of(95.0, "USD");
        
        Order order = new Order(customer, items, total, PaymentMethod.CREDIT_CARD);
        
        assertNotNull(order.getId());
        assertEquals(customer, order.getCustomer());
        assertEquals(1, order.getItems().size());
        assertEquals(total, order.getTotalPrice());
        assertEquals(PaymentMethod.CREDIT_CARD, order.getPaymentMethod());
        assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenCustomerIsNull() {
        List<OrderItem> items = List.of(createOrderItem());
        Money total = Money.of(95.0, "USD");
        
        assertThrows(IllegalArgumentException.class, 
                () -> new Order(null, items, total, PaymentMethod.CREDIT_CARD));
    }

    @Test
    void shouldThrowExceptionWhenItemsIsEmpty() {
        Customer customer = createCustomer();
        Money total = Money.of(95.0, "USD");
        
        assertThrows(IllegalArgumentException.class, 
                () -> new Order(customer, List.of(), total, PaymentMethod.CREDIT_CARD));
    }

    @Test
    void shouldMarkOrderAsPaid() {
        Customer customer = createCustomer();
        List<OrderItem> items = List.of(createOrderItem());
        Money total = Money.of(95.0, "USD");
        Order order = new Order(customer, items, total, PaymentMethod.CREDIT_CARD);
        
        order.markPaid();
        
        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    @Test
    void shouldMarkOrderAsPaymentFailed() {
        Customer customer = createCustomer();
        List<OrderItem> items = List.of(createOrderItem());
        Money total = Money.of(95.0, "USD");
        Order order = new Order(customer, items, total, PaymentMethod.CREDIT_CARD);
        
        order.markPaymentFailed();
        
        assertEquals(OrderStatus.PAYMENT_FAILED, order.getStatus());
    }

    @Test
    void shouldCancelOrder() {
        Customer customer = createCustomer();
        List<OrderItem> items = List.of(createOrderItem());
        Money total = Money.of(95.0, "USD");
        Order order = new Order(customer, items, total, PaymentMethod.CREDIT_CARD);
        
        order.cancel();
        
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void shouldReturnUnmodifiableItemsList() {
        Customer customer = createCustomer();
        List<OrderItem> items = List.of(createOrderItem());
        Money total = Money.of(95.0, "USD");
        Order order = new Order(customer, items, total, PaymentMethod.CREDIT_CARD);
        
        List<OrderItem> orderItems = order.getItems();
        
        assertThrows(UnsupportedOperationException.class, 
                () -> orderItems.add(createOrderItem()));
    }
}
