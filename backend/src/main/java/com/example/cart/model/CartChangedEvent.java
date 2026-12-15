package com.example.cart.model;

import java.time.Instant;

public record CartChangedEvent(String cartId, ShoppingCart cart, Instant occurredAt) {
}
