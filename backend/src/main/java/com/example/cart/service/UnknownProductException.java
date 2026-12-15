package com.example.cart.service;

public class UnknownProductException extends RuntimeException {
    public UnknownProductException(String productId) {
        super("Unknown product: " + productId);
    }
}
