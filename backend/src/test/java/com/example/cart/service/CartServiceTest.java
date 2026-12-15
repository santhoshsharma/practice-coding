package com.example.cart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import com.example.cart.model.ShoppingCart;

class CartServiceTest {
    private final Map<String, ShoppingCart> carts = new HashMap<>();
    private final CartService service = new CartService(
            new CartRepository() {
                @Override
                public Optional<ShoppingCart> findById(String cartId) {
                    return Optional.ofNullable(carts.get(cartId));
                }

                @Override
                public void save(ShoppingCart cart) {
                    carts.put(cart.cartId(), cart);
                }
            },
            new ProductCatalog(),
            cart -> { });

    @Test
    void addUpdateAndRemoveItemsRecalculatesCart() {
        var added = service.add("test-cart", "mug", 2);
        assertEquals(new BigDecimal("36.00"), added.total());

        var updated = service.setQuantity("test-cart", "mug", 3);
        assertEquals(new BigDecimal("54.00"), updated.total());

        var removed = service.remove("test-cart", "mug");
        assertEquals(0, removed.items().size());
        assertEquals(BigDecimal.ZERO, removed.total());
    }

    @Test
    void rejectsQuantityOutsideAllowedRange() {
        assertThrows(InvalidQuantityException.class, () -> service.add("test-cart", "mug", 0));
        assertThrows(InvalidQuantityException.class, () -> service.add("test-cart", "mug", 100));
    }

    @Test
    void addingExistingProductIncreasesItsQuantity() {
        service.add("test-cart", "mug", 2);
        var cart = service.add("test-cart", "mug", 3);
        assertEquals(1, cart.items().size());
        assertEquals(5, cart.items().get(0).quantity());
    }
}
