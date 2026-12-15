package com.example.cart.model;

import java.math.BigDecimal;

public record CartLine(String productId, String name, BigDecimal unitPrice, int quantity) {
    public BigDecimal lineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
