package com.assignment01.ecommerce.application.port;

import com.assignment01.ecommerce.domain.Order;

public interface OrderRepository {

    void save(Order order);

    Order findById(String id);
}

