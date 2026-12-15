package com.example.cart.service;

import com.example.cart.model.ShoppingCart;

public interface CartEventPublisher {
    void publish(ShoppingCart cart);
}
