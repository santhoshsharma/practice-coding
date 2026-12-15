package com.example.cart.infra;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.apache.kafka.common.KafkaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.example.cart.model.CartChangedEvent;
import com.example.cart.model.ShoppingCart;
import com.example.cart.service.CartEventPublisher;

@Component
public class KafkaCartEventPublisher implements CartEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(KafkaCartEventPublisher.class);
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public KafkaCartEventPublisher(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.topic:cart-events}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void publish(ShoppingCart cart) {
        try {
            kafkaTemplate.send(topic, cart.cartId(),
                    new CartChangedEvent(cart.cartId(), cart, java.time.Instant.now()))
                    .whenComplete((result, failure) -> {
                        if (failure != null) {
                            log.error("Failed to publish cart change for {}", cart.cartId(), failure);
                        }
                    });
        } catch (KafkaException failure) {
            log.error("Failed to publish cart change for {}", cart.cartId(), failure);
        }
    }
}
