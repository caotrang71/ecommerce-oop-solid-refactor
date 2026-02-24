package com.assignment01.ecommerce.infrastructure.stock;

import com.assignment01.ecommerce.application.port.StockService;
import com.assignment01.ecommerce.domain.Product;

public class SimpleStockService implements StockService {

    @Override
    public void ensureInStock(Product product, int quantity) {
        if (!product.hasStockFor(quantity)) {
            throw new IllegalStateException("Insufficient stock for product " + product.getId());
        }
    }

    @Override
    public void reserve(Product product, int quantity) {
        product.decreaseStock(quantity);
    }
}

