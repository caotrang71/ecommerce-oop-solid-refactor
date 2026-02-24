package com.assignment01.ecommerce.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MoneyTest {

    @Test
    void shouldCreateMoneyWithValidValues() {
        Money money = Money.of(100.0, "USD");
        
        assertEquals(BigDecimal.valueOf(100.0), money.getAmount());
        assertEquals("USD", money.getCurrency());
    }

    @Test
    void shouldThrowExceptionWhenAmountIsNull() {
        assertThrows(IllegalArgumentException.class, 
                () -> new Money(null, "USD"));
    }

    @Test
    void shouldThrowExceptionWhenCurrencyIsBlank() {
        assertThrows(IllegalArgumentException.class, 
                () -> new Money(BigDecimal.TEN, ""));
    }

    @Test
    void shouldAddTwoMoneyValuesWithSameCurrency() {
        Money m1 = Money.of(50.0, "USD");
        Money m2 = Money.of(30.0, "USD");
        
        Money result = m1.add(m2);
        
        assertEquals(BigDecimal.valueOf(80.0), result.getAmount());
        assertEquals("USD", result.getCurrency());
    }

    @Test
    void shouldThrowExceptionWhenAddingDifferentCurrencies() {
        Money usd = Money.of(50.0, "USD");
        Money eur = Money.of(30.0, "EUR");
        
        assertThrows(IllegalArgumentException.class, () -> usd.add(eur));
    }

    @Test
    void shouldSubtractTwoMoneyValues() {
        Money m1 = Money.of(100.0, "USD");
        Money m2 = Money.of(30.0, "USD");
        
        Money result = m1.subtract(m2);
        
        assertEquals(BigDecimal.valueOf(70.0), result.getAmount());
    }

    @Test
    void shouldMultiplyByFactor() {
        Money money = Money.of(25.0, "USD");
        
        Money result = money.multiply(4);
        
        assertEquals(BigDecimal.valueOf(100.0), result.getAmount());
    }

    @Test
    void shouldDetectNegativeAmount() {
        Money negative = new Money(BigDecimal.valueOf(-10), "USD");
        Money positive = Money.of(10.0, "USD");
        
        assertTrue(negative.isNegative());
        assertFalse(positive.isNegative());
    }

    @Test
    void shouldBeEqualForSameAmountAndCurrency() {
        Money m1 = Money.of(100.0, "USD");
        Money m2 = Money.of(100.0, "USD");
        
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());
    }
}
