package com.example.cart.service;

import java.util.Optional;

import com.example.cart.model.ShoppingCart;

public interface CartRepository {
    Optional<ShoppingCart> findById(String cartId);

    void save(ShoppingCart cart);
}
