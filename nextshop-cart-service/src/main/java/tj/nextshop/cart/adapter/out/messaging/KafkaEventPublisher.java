package tj.nextshop.cart.adapter.out.messaging;


import tj.nextshop.cart.application.port.out.EventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaEventPublisher implements EventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String CART_EVENTS_TOPIC = "cart-events";

    @Override
    public void publishCartUpdated(Object event) {
        try {
            CompletableFuture<SendResult<String, Object>> future =
                    kafkaTemplate.send(CART_EVENTS_TOPIC, "cart-updated", event);

            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.debug("Cart event published successfully");
                } else {
                    log.error("Failed to publish cart event: {}", ex.getMessage());
                }
            });
        } catch (Exception e) {
            log.error("Error publishing cart event to Kafka", e);
        }
    }
}
