package tj.nextshop.inventory.application.service;

import tj.nextshop.inventory.adapter.out.persistence.entity.OutboxEntity;
import tj.nextshop.inventory.application.port.out.EventPublisher;
import tj.nextshop.inventory.application.port.out.OutboxRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxPublisher {

    private final OutboxRepository outboxRepository;
    private final EventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    @Value("${outbox.publisher.enabled:true}")
    private boolean enabled;

    @Value("${outbox.publisher.batch-size:100}")
    private int batchSize;

    @Scheduled(fixedDelayString = "${outbox.publisher.interval:5000}")
    @Transactional
    public void publishPendingEvents() {
        if (!enabled) {
            return;
        }

        List<OutboxEntity> pendingEvents = outboxRepository.findPendingEvents(batchSize);

        if (pendingEvents.isEmpty()) {
            return;
        }

        log.info("Publishing {} pending events from outbox", pendingEvents.size());

        for (OutboxEntity event : pendingEvents) {
            try {
                publishEvent(event);
                outboxRepository.markAsProcessed(event.getId());
            } catch (Exception e) {
                log.error("Failed to publish event: {}", event.getId(), e);
                outboxRepository.markAsFailed(event.getId(), e.getMessage());
            }
        }
    }

    @Scheduled(fixedDelayString = "${outbox.publisher.retry-interval:60000}")
    @Transactional
    public void retryFailedEvents() {
        if (!enabled) {
            return;
        }

        List<OutboxEntity> failedEvents = outboxRepository.findFailedEventsForRetry(batchSize);

        if (failedEvents.isEmpty()) {
            return;
        }

        log.info("Retrying {} failed events", failedEvents.size());

        for (OutboxEntity event : failedEvents) {
            try {
                publishEvent(event);
                outboxRepository.markAsProcessed(event.getId());
            } catch (Exception e) {
                log.error("Retry failed for event: {}", event.getId(), e);
                outboxRepository.markAsFailed(event.getId(), e.getMessage());
            }
        }
    }

    private void publishEvent(OutboxEntity event) throws Exception {
        Object payload = objectMapper.readValue(event.getPayload(), Object.class);

        switch (event.getEventType()) {
            case "STOCK_RESERVED":
                eventPublisher.publishStockReserved(payload);
                break;
            case "STOCK_RELEASED":
                eventPublisher.publishStockReleased(payload);
                break;
            case "STOCK_UPDATED":
            case "STOCK_CREATED":
            case "STOCK_RESTOCKED":
                eventPublisher.publishStockUpdated(payload);
                break;
            default:
                log.warn("Unknown event type: {}", event.getEventType());
        }
    }
}