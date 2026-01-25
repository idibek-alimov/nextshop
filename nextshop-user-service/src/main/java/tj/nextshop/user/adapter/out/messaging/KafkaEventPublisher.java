package tj.nextshop.user.adapter.out.messaging;


import tj.nextshop.common.constants.KafkaTopics;
import tj.nextshop.user.application.port.out.EventPublisher;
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

    @Override
    public void publishUserRegistered(Object event) {
        publish(KafkaTopics.USER_REGISTERED, event);
    }

    @Override
    public void publishUserUpdated(Object event) {
        publish(KafkaTopics.USER_UPDATED, event);
    }

    private void publish(String topic, Object event) {
        try {
            CompletableFuture<SendResult<String, Object>> future =
                    kafkaTemplate.send(topic, event);

            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Event published to topic {}: {}", topic, event);
                } else {
                    log.error("Failed to publish event to topic {}: {}", topic, ex.getMessage());
                }
            });
        } catch (Exception e) {
            log.error("Error publishing event to Kafka", e);
        }
    }
}