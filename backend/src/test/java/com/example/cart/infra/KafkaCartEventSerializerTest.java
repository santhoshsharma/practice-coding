package com.example.cart.infra;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import com.example.cart.model.CartChangedEvent;
import com.example.cart.model.CartLine;
import com.example.cart.model.ShoppingCart;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

class KafkaCartEventSerializerTest {
    @Test
    void serializesCartEventsWithJackson3() {
        var cart = new ShoppingCart("sample-cart", List.of(new CartLine(
                "mug", "Studio mug", new BigDecimal("18.00"), 2)));
        var event = new CartChangedEvent("sample-cart", cart, Instant.parse("2026-01-01T00:00:00Z"));
        var serializer = new JacksonJsonSerializer<CartChangedEvent>();

        var json = new String(serializer.serialize("cart-events", event), StandardCharsets.UTF_8);

        assertTrue(json.contains("\"cartId\":\"sample-cart\""));
        assertTrue(json.contains("\"quantity\":2"));
    }
}
