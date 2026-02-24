package com.assignment01.ecommerce.application.port;

import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.Product;

public interface DiscountPolicy {

    Money calculateDiscount(Product product, int quantity);
}

