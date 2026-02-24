package com.assignment01.ecommerce.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @Test
    void shouldCreateProductWithValidValues() {
        Money price = Money.of(50.0, "USD");
        Product product = new Product("p1", "T-Shirt", "FASHION", price, 100);
        
        assertEquals("p1", product.getId());
        assertEquals("T-Shirt", product.getName());
        assertEquals("FASHION", product.getCategory());
        assertEquals(price, product.getPrice());
        assertEquals(100, product.getAvailableStock());
    }

    @Test
    void shouldThrowExceptionWhenIdIsBlank() {
        assertThrows(IllegalArgumentException.class, 
                () -> new Product("", "Name", "CAT", Money.of(10.0, "USD"), 10));
    }

    @Test
    void shouldThrowExceptionWhenNameIsBlank() {
        assertThrows(IllegalArgumentException.class, 
                () -> new Product("p1", "", "CAT", Money.of(10.0, "USD"), 10));
    }

    @Test
    void shouldThrowExceptionWhenCategoryIsBlank() {
        assertThrows(IllegalArgumentException.class, 
                () -> new Product("p1", "Name", "", Money.of(10.0, "USD"), 10));
    }

    @Test
    void shouldThrowExceptionWhenPriceIsNull() {
        assertThrows(IllegalArgumentException.class, 
                () -> new Product("p1", "Name", "CAT", null, 10));
    }

    @Test
    void shouldThrowExceptionWhenStockIsNegative() {
        assertThrows(IllegalArgumentException.class, 
                () -> new Product("p1", "Name", "CAT", Money.of(10.0, "USD"), -1));
    }
}
