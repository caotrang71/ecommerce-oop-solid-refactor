package com.assignment01.ecommerce.infrastructure.pricing;

import com.assignment01.ecommerce.application.port.DiscountPolicy;
import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.Product;

import java.math.BigDecimal;

public class CategoryDiscountPolicy implements DiscountPolicy {

    private final String category;
    private final BigDecimal percentage; // 0.10 = 10 percent

    public CategoryDiscountPolicy(String category, BigDecimal percentage) {
        this.category = category;
        this.percentage = percentage;
    }

    @Override
    public Money calculateDiscount(Product product, int quantity) {
        if (!product.getCategory().equalsIgnoreCase(category)) {
            return Money.of(0, product.getPrice().getCurrency());
        }
        BigDecimal lineAmount = product.getPrice().getAmount().multiply(BigDecimal.valueOf(quantity));
        BigDecimal discountAmount = lineAmount.multiply(percentage);
        return new Money(discountAmount, product.getPrice().getCurrency());
    }
}

