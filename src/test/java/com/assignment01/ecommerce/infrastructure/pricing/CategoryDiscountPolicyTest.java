package com.assignment01.ecommerce.infrastructure.pricing;

import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CategoryDiscountPolicyTest {

    @Test
    void shouldApplyDiscountToMatchingCategory() {
        CategoryDiscountPolicy policy = new CategoryDiscountPolicy("FASHION", new BigDecimal("0.10"));
        Product product = new Product("p1", "T-Shirt", "FASHION", Money.of(100.0, "USD"), 50);
        
        Money discount = policy.calculateDiscount(product, 2);
        
        // 100 * 2 * 0.10 = 20
        assertEquals(0, new BigDecimal("20.00").compareTo(discount.getAmount()));
    }

    @Test
    void shouldReturnZeroDiscountForNonMatchingCategory() {
        CategoryDiscountPolicy policy = new CategoryDiscountPolicy("FASHION", new BigDecimal("0.10"));
        Product product = new Product("p1", "Laptop", "ELECTRONICS", Money.of(1000.0, "USD"), 10);
        
        Money discount = policy.calculateDiscount(product, 1);
        
        assertEquals(0, BigDecimal.ZERO.compareTo(discount.getAmount()));
    }

    @Test
    void shouldBeCaseInsensitiveForCategoryMatch() {
        CategoryDiscountPolicy policy = new CategoryDiscountPolicy("fashion", new BigDecimal("0.15"));
        Product product = new Product("p1", "T-Shirt", "FASHION", Money.of(200.0, "USD"), 50);
        
        Money discount = policy.calculateDiscount(product, 1);
        
        // 200 * 1 * 0.15 = 30
        assertEquals(0, new BigDecimal("30.00").compareTo(discount.getAmount()));
    }
}
