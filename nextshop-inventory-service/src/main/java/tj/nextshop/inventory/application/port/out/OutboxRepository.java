package tj.nextshop.inventory.application.port.out;


import tj.nextshop.inventory.adapter.out.persistence.entity.OutboxEntity;

import java.util.List;

public interface OutboxRepository {

    OutboxEntity save(OutboxEntity entity);

    List<OutboxEntity> findPendingEvents(int limit);

    List<OutboxEntity> findFailedEventsForRetry(int limit);

    void markAsProcessed(Long id);

    void markAsFailed(Long id, String errorMessage);
}
