package com.assignment01.ecommerce.application.port;

import com.assignment01.ecommerce.domain.Money;
import com.assignment01.ecommerce.domain.Product;

public interface PricingService {

    Money calculateLineTotal(Product product, int quantity);
}

