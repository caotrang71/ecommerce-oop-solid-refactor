package com.assignment01.ecommerce.infrastructure.pricing;

import com.assignment01.ecommerce.application.port.DiscountPolicy;
import com.assignment01.ecommerce.application.port.PricingService;
import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.Product;

import java.math.BigDecimal;

public class SimplePricingService implements PricingService {

    private final DiscountPolicy discountPolicy;

    public SimplePricingService(DiscountPolicy discountPolicy) {
        this.discountPolicy = discountPolicy;
    }

    @Override
    public Money calculateLineTotal(Product product, int quantity) {
        Money unitPrice = product.getPrice();
        Money discount = discountPolicy.calculateDiscount(product, quantity);

        BigDecimal lineAmount = unitPrice.getAmount().multiply(BigDecimal.valueOf(quantity));
        Money lineTotalBeforeDiscount = new Money(lineAmount, unitPrice.getCurrency());
        Money totalAfterDiscount = lineTotalBeforeDiscount.subtract(discount);
        if (totalAfterDiscount.isNegative()) {
            return Money.of(0, unitPrice.getCurrency());
        }
        return totalAfterDiscount;
    }
}

