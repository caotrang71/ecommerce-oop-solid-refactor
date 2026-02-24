package com.assignment01.ecommerce.domain;

public class OrderItem {

    private final Product product;
    private final int quantity;
    private final Money unitPrice;
    private final Money discount;
    private final Money totalPrice;

    public OrderItem(Product product, int quantity, Money unitPrice, Money discount, Money totalPrice) {
        if (product == null) {
            throw new IllegalArgumentException("product must not be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        if (unitPrice == null) {
            throw new IllegalArgumentException("unitPrice must not be null");
        }
        if (discount == null) {
            throw new IllegalArgumentException("discount must not be null");
        }
        if (totalPrice == null) {
            throw new IllegalArgumentException("totalPrice must not be null");
        }
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.discount = discount;
        this.totalPrice = totalPrice;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public Money getUnitPrice() {
        return unitPrice;
    }

    public Money getDiscount() {
        return discount;
    }

    public Money getTotalPrice() {
        return totalPrice;
    }
}

