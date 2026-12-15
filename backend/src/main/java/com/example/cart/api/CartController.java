package com.example.cart.api;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.cart.model.Product;
import com.example.cart.model.ShoppingCart;
import com.example.cart.service.CartService;
import com.example.cart.service.ProductCatalog;

@RestController
@RequestMapping("/api")
public class CartController {
    private final CartService cartService;
    private final ProductCatalog catalog;

    public CartController(CartService cartService, ProductCatalog catalog) {
        this.cartService = cartService;
        this.catalog = catalog;
    }

    @GetMapping("/products")
    public List<Product> products() {
        return catalog.all();
    }

    @GetMapping("/cart/{cartId}")
    public ShoppingCart getCart(@PathVariable String cartId) {
        return cartService.get(cartId);
    }

    @PostMapping("/cart/{cartId}/items")
    public ShoppingCart addItem(@PathVariable String cartId, @RequestBody QuantityRequest request) {
        return cartService.add(cartId, request.productId(), request.quantity());
    }

    @PutMapping("/cart/{cartId}/items/{productId}")
    public ShoppingCart setQuantity(
            @PathVariable String cartId,
            @PathVariable String productId,
            @RequestBody QuantityRequest request) {
        return cartService.setQuantity(cartId, productId, request.quantity());
    }

    @DeleteMapping("/cart/{cartId}/items/{productId}")
    public ShoppingCart removeItem(@PathVariable String cartId, @PathVariable String productId) {
        return cartService.remove(cartId, productId);
    }

    @DeleteMapping("/cart/{cartId}")
    public ShoppingCart clearCart(@PathVariable String cartId) {
        return cartService.clear(cartId);
    }

    public record QuantityRequest(String productId, int quantity) {
    }
}
