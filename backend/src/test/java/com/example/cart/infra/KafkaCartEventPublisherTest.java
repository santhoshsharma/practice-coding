package com.example.cart.infra;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.List;

import org.apache.kafka.common.KafkaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import com.example.cart.model.ShoppingCart;

@ExtendWith(MockitoExtension.class)
class KafkaCartEventPublisherTest {
    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Test
    void producerConstructionFailureDoesNotFailCartMutation() {
        when(kafkaTemplate.send(eq("cart-events"), eq("sample-cart"), any()))
                .thenThrow(new KafkaException("Could not construct producer"));
        var publisher = new KafkaCartEventPublisher(kafkaTemplate, "cart-events");

        assertDoesNotThrow(() -> publisher.publish(new ShoppingCart("sample-cart", List.of())));
    }
}
