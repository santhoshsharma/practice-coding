package com.example.cart.service;

public class InvalidQuantityException extends RuntimeException {
    public InvalidQuantityException() {
        super("Quantity must be between 1 and 99");
    }
}
