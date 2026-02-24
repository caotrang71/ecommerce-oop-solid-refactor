package com.assignment01.ecommerce.domain;

import java.util.Objects;

public class Product {

    private final String id;
    private final String name;
    private final String category;
    private final Money price;
    private int availableStock;

    public Product(String id, String name, String category, Money price, int availableStock) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("category must not be blank");
        }
        if (price == null) {
            throw new IllegalArgumentException("price must not be null");
        }
        if (availableStock < 0) {
            throw new IllegalArgumentException("availableStock must not be negative");
        }
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.availableStock = availableStock;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public Money getPrice() {
        return price;
    }

    public int getAvailableStock() {
        return availableStock;
    }

    public boolean hasStockFor(int quantity) {
        return availableStock >= quantity;
    }

    public void decreaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        if (!hasStockFor(quantity)) {
            throw new IllegalStateException("Insufficient stock for product " + id);
        }
        availableStock -= quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return id.equals(product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
