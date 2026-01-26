package tj.nextshop.inventory.adapter.out.persistence;


import tj.nextshop.inventory.adapter.out.persistence.entity.InventoryEntity;
import tj.nextshop.inventory.application.port.out.InventoryRepository;
import tj.nextshop.inventory.domain.model.Inventory;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class InventoryPersistenceAdapter implements InventoryRepository {

    private final InventoryJpaRepository jpaRepository;
    private final InventoryMapper mapper;

    @Override
    public Inventory save(Inventory inventory) {
        InventoryEntity entity = mapper.toEntity(inventory);
        entity = jpaRepository.save(entity);
        return mapper.toDomain(entity);
    }

    @Override
    public Optional<Inventory> findByProductId(String productId) {
        return jpaRepository.findByProductId(productId)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Inventory> findByProductIdWithLock(String productId) {
        return jpaRepository.findByProductIdWithLock(productId)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsByProductId(String productId) {
        return jpaRepository.existsByProductId(productId);
    }

    @Override
    public List<Inventory> findLowStockItems() {
        return jpaRepository.findLowStockItems().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Inventory> findAllByProductIds(List<String> productIds) {
        return jpaRepository.findAllByProductIds(productIds).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
}

