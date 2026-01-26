package tj.nextshop.inventory.adapter.out.messaging;


import tj.nextshop.inventory.application.port.out.EventPublisher;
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
    private static final String INVENTORY_EVENTS_TOPIC = "inventory-events";

    @Override
    public void publishStockReserved(Object event) {
        publish(INVENTORY_EVENTS_TOPIC, "stock-reserved", event);
    }

    @Override
    public void publishStockReleased(Object event) {
        publish(INVENTORY_EVENTS_TOPIC, "stock-released", event);
    }

    @Override
    public void publishStockUpdated(Object event) {
        publish(INVENTORY_EVENTS_TOPIC, "stock-updated", event);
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
