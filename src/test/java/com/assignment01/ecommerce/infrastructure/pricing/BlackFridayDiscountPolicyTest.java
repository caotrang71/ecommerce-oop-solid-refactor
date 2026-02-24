package com.assignment01.ecommerce.infrastructure.pricing;

import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class BlackFridayDiscountPolicyTest {

    @Test
    void shouldApplyDiscountToAllProducts() {
        BlackFridayDiscountPolicy policy = new BlackFridayDiscountPolicy(new BigDecimal("0.20"));
        Product product = new Product("p1", "Laptop", "ELECTRONICS", Money.of(1000.0, "USD"), 10);
        
        Money discount = policy.calculateDiscount(product, 1);
        
        // 1000 * 1 * 0.20 = 200
        assertEquals(0, new BigDecimal("200.00").compareTo(discount.getAmount()));
    }

    @Test
    void shouldCalculateDiscountForMultipleQuantity() {
        BlackFridayDiscountPolicy policy = new BlackFridayDiscountPolicy(new BigDecimal("0.20"));
        Product product = new Product("p1", "T-Shirt", "FASHION", Money.of(50.0, "USD"), 100);
        
        Money discount = policy.calculateDiscount(product, 3);
        
        // 50 * 3 * 0.20 = 30
        assertEquals(0, new BigDecimal("30.00").compareTo(discount.getAmount()));
    }

    @Test
    void shouldApplyDifferentPercentages() {
        BlackFridayDiscountPolicy policy10 = new BlackFridayDiscountPolicy(new BigDecimal("0.10"));
        BlackFridayDiscountPolicy policy25 = new BlackFridayDiscountPolicy(new BigDecimal("0.25"));
        Product product = new Product("p1", "Item", "CAT", Money.of(100.0, "USD"), 50);
        
        Money discount10 = policy10.calculateDiscount(product, 1);
        Money discount25 = policy25.calculateDiscount(product, 1);
        
        assertEquals(0, new BigDecimal("10.00").compareTo(discount10.getAmount()));
        assertEquals(0, new BigDecimal("25.00").compareTo(discount25.getAmount()));
    }
}
