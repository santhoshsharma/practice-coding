package com.example.cart.model;

import java.math.BigDecimal;
import java.util.List;

public record ShoppingCart(String cartId, List<CartLine> items) {
    public ShoppingCart {
        items = List.copyOf(items);
    }

    public BigDecimal total() {
        return items.stream().map(CartLine::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
