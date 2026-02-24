package com.assignment01.ecommerce.infrastructure.persistence;

import com.assignment01.ecommerce.application.port.ProductRepository;
import com.assignment01.ecommerce.domain.Product;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryProductRepository implements ProductRepository {

    private final Map<String, Product> storage = new ConcurrentHashMap<>();

    public void add(Product product) {
        storage.put(product.getId(), product);
    }

    @Override
    public Product findById(String id) {
        Product product = storage.get(id);
        if (product == null) {
            throw new IllegalArgumentException("Product not found: " + id);
        }
        return product;
    }
}

