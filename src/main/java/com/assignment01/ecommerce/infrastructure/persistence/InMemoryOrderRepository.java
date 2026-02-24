package com.assignment01.ecommerce.infrastructure.persistence;

import com.assignment01.ecommerce.application.port.OrderRepository;
import com.assignment01.ecommerce.domain.Order;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryOrderRepository implements OrderRepository {

    private final Map<String, Order> storage = new ConcurrentHashMap<>();

    @Override
    public void save(Order order) {
        storage.put(order.getId(), order);
    }

    @Override
    public Order findById(String id) {
        return storage.get(id);
    }
}

