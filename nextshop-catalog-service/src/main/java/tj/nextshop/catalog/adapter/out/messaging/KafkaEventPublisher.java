package tj.nextshop.catalog.adapter.out.messaging;


import tj.nextshop.catalog.application.port.out.EventPublisher;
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
    private static final String CATALOG_EVENTS_TOPIC = "catalog-events";

    @Override
    public void publishProductCreated(Object event) {
        publish(CATALOG_EVENTS_TOPIC, "product-created", event);
    }

    @Override
    public void publishProductUpdated(Object event) {
        publish(CATALOG_EVENTS_TOPIC, "product-updated", event);
    }

    @Override
    public void publishProductDeleted(Object event) {
        publish(CATALOG_EVENTS_TOPIC, "product-deleted", event);
    }

    private void publish(String topic, String eventType, Object event) {
        try {
            CompletableFuture<SendResult<String, Object>> future =
                    kafkaTemplate.send(topic, eventType, event);

            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Event published to topic {}: {}", topic, eventType);
                } else {
                    log.error("Failed to publish event to topic {}: {}", topic, ex.getMessage());
                }
            });
        } catch (Exception e) {
            log.error("Error publishing event to Kafka", e);
        }
    }
}