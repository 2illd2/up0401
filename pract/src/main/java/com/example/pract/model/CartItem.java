package com.example.pract.model;

import java.math.BigDecimal;

public class CartItem {

    private CoffeeProduct product;
    private int quantity;

    public CartItem(CoffeeProduct product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public CoffeeProduct getProduct() {
        return product;
    }

    public void setProduct(CoffeeProduct product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getTotalPrice() {
        if (product == null || product.getPrice() == null) {
            return BigDecimal.ZERO;
        }
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
