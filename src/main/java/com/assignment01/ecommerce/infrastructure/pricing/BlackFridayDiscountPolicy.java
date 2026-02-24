package com.assignment01.ecommerce.infrastructure.pricing;

import com.assignment01.ecommerce.application.port.DiscountPolicy;
import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.Product;

import java.math.BigDecimal;

public class BlackFridayDiscountPolicy implements DiscountPolicy {

    private final BigDecimal percentage; // 0.20 = 20 percent

    public BlackFridayDiscountPolicy(BigDecimal percentage) {
        this.percentage = percentage;
    }

    @Override
    public Money calculateDiscount(Product product, int quantity) {
        BigDecimal lineAmount = product.getPrice().getAmount().multiply(BigDecimal.valueOf(quantity));
        BigDecimal discountAmount = lineAmount.multiply(percentage);
        return new Money(discountAmount, product.getPrice().getCurrency());
    }
}

