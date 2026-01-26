package tj.nextshop.inventory.adapter.out.persistence;


import tj.nextshop.inventory.adapter.out.persistence.entity.OutboxEntity;
import tj.nextshop.inventory.application.port.out.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OutboxPersistenceAdapter implements OutboxRepository {

    private final OutboxJpaRepository jpaRepository;

    @Override
    public OutboxEntity save(OutboxEntity entity) {
        return jpaRepository.save(entity);
    }

    @Override
    public List<OutboxEntity> findPendingEvents(int limit) {
        return jpaRepository.findPendingEvents(limit);
    }

    @Override
    public List<OutboxEntity> findFailedEventsForRetry(int limit) {
        return jpaRepository.findFailedEventsForRetry(limit);
    }

    @Override
    public void markAsProcessed(Long id) {
        jpaRepository.findById(id).ifPresent(entity -> {
            entity.setStatus("PROCESSED");
            entity.setProcessedAt(LocalDateTime.now());
            jpaRepository.save(entity);
        });
    }

    @Override
    public void markAsFailed(Long id, String errorMessage) {
        jpaRepository.findById(id).ifPresent(entity -> {
            entity.setStatus("FAILED");
            entity.setRetryCount(entity.getRetryCount() + 1);
            entity.setErrorMessage(errorMessage);
            jpaRepository.save(entity);
        });
    }
}
