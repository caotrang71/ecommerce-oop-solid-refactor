package com.assignment01.ecommerce.application.port;

import com.assignment01.ecommerce.domain.Product;

public interface StockService {

    void ensureInStock(Product product, int quantity);

    void reserve(Product product, int quantity);
}

