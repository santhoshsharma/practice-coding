package com.example.cart.model;

import java.math.BigDecimal;

public record Product(String id, String name, String description, BigDecimal price, String emoji) {
}
