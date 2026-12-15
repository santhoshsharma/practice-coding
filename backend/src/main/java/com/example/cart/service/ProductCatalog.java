package com.example.cart.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;
import com.example.cart.model.Product;

@Component
public class ProductCatalog {
    private final List<Product> products = List.of(
            new Product("mug", "Studio mug", "A sturdy ceramic mug for your daily brew.", new BigDecimal("18.00"), "☕"),
            new Product("tote", "Market tote", "Roomy recycled cotton for everyday errands.", new BigDecimal("24.50"), "👜"),
            new Product("notebook", "Field notes", "A pocket-sized notebook with 160 dotted pages.", new BigDecimal("12.00"), "📓"),
            new Product("bottle", "Trail bottle", "Insulated stainless steel, keeps drinks cold for hours.", new BigDecimal("32.00"), "🧴")
    );

    public List<Product> all() {
        return products;
    }

    public Product find(String id) {
        return products.stream().filter(product -> product.id().equals(id)).findFirst()
                .orElseThrow(() -> new UnknownProductException(id));
    }
}
