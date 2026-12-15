package com.example.cart.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import com.example.cart.model.CartLine;
import com.example.cart.model.ShoppingCart;

@Service
public class CartService {
    private final CartRepository repository;
    private final ProductCatalog catalog;
    private final CartEventPublisher eventPublisher;

    public CartService(CartRepository repository, ProductCatalog catalog, CartEventPublisher eventPublisher) {
        this.repository = repository;
        this.catalog = catalog;
        this.eventPublisher = eventPublisher;
    }

    public ShoppingCart get(String cartId) {
        return repository.findById(cartId).orElseGet(() -> new ShoppingCart(cartId, List.of()));
    }

    public ShoppingCart add(String cartId, String productId, int quantity) {
        validateQuantity(quantity);
        var product = catalog.find(productId);
        var items = new ArrayList<>(get(cartId).items());
        var existing = items.stream().filter(item -> item.productId().equals(productId)).findFirst();
        if (existing.isPresent()) {
            var old = existing.get();
            int nextQuantity = old.quantity() + quantity;
            validateQuantity(nextQuantity);
            items.replaceAll(item -> item.productId().equals(productId)
                    ? new CartLine(product.id(), product.name(), product.price(), nextQuantity) : item);
        } else {
            items.add(new CartLine(product.id(), product.name(), product.price(), quantity));
        }
        return saveAndPublish(new ShoppingCart(cartId, items));
    }

    public ShoppingCart setQuantity(String cartId, String productId, int quantity) {
        validateQuantity(quantity);
        var product = catalog.find(productId);
        var current = get(cartId);
        if (current.items().stream().noneMatch(item -> item.productId().equals(productId))) {
            throw new UnknownProductException(productId);
        }
        var items = current.items().stream().map(item -> item.productId().equals(productId)
                ? new CartLine(product.id(), product.name(), product.price(), quantity) : item).toList();
        return saveAndPublish(new ShoppingCart(cartId, items));
    }

    public ShoppingCart remove(String cartId, String productId) {
        var current = get(cartId);
        var items = current.items().stream().filter(item -> !item.productId().equals(productId)).toList();
        return saveAndPublish(new ShoppingCart(cartId, items));
    }

    public ShoppingCart clear(String cartId) {
        return saveAndPublish(new ShoppingCart(cartId, List.of()));
    }

    private ShoppingCart saveAndPublish(ShoppingCart cart) {
        repository.save(cart);
        eventPublisher.publish(cart);
        return cart;
    }

    private void validateQuantity(int quantity) {
        if (quantity < 1 || quantity > 99) {
            throw new InvalidQuantityException();
        }
    }
}
