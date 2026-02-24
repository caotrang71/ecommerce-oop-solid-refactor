package com.assignment01.ecommerce.application.port;

import com.assignment01.ecommerce.domain.Product;

public interface ProductRepository {

    Product findById(String id);
}

